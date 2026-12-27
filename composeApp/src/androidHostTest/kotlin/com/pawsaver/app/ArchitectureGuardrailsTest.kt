package com.pawsaver.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue as kotlinAssertTrue

// Protected Konsist architecture guardrails: do not weaken or delete without maintainer approval.
class ArchitectureGuardrailsTest {

    private val projectRoot: File by lazy {
        val cwd = File(System.getProperty("user.dir") ?: ".").canonicalFile
        if (File(cwd, "settings.gradle.kts").exists()) cwd else cwd.parentFile
    }

    private val productionScope by lazy {
        Konsist.scopeFromProduction()
    }

    private val productionFiles by lazy {
        val filtered = productionScope.files.filter { file ->
            val path = file.path.replace('\\', '/')
            !path.contains("/build/") &&
                !path.contains("/src/commonTest/") &&
                !path.contains("/src/androidHostTest/") &&
                !path.contains("/src/androidTest/") &&
                !path.contains("/src/iosTest/") &&
                !path.contains("/src/test/")
        }
        kotlinAssertTrue(filtered.isNotEmpty(), "Konsist scope must not be empty (root=$projectRoot)")
        val relPaths = filtered.map { relativePath(it.path) }
        kotlinAssertTrue(relPaths.any { it.startsWith("core/") }, "Konsist scope must include core/ modules")
        kotlinAssertTrue(relPaths.any { it.startsWith("feature/") }, "Konsist scope must include feature/ modules")
        filtered
    }

    private fun relativePath(absolutePath: String): String =
        File(absolutePath).relativeTo(projectRoot).invariantSeparatorsPath

    private fun extractComposableBlocks(content: String): List<String> {
        val blocks = mutableListOf<String>()
        val marker = Regex("""\bcomposable\s*<[^>]+>\s*\{""")
        var searchFrom = 0
        while (searchFrom < content.length) {
            val match = marker.find(content, searchFrom) ?: break
            val openIndex = match.range.last
            var depth = 0
            var endIndex = openIndex
            while (endIndex < content.length) {
                when (content[endIndex]) {
                    '{' -> depth++
                    '}' -> depth--
                }
                if (depth == 0) break
                endIndex++
            }
            blocks += content.substring(openIndex, (endIndex + 1).coerceAtMost(content.length))
            searchFrom = (endIndex + 1).coerceAtLeast(match.range.last + 1)
        }
        return blocks
    }

    @Test
    fun `feature ui layer must not depend on data implementations or network`() {
        val violations = mutableListOf<String>()
        val forbiddenPrefixes = listOf(
            "com.pawsaver.app.network.",
            "io.ktor."
        )

        productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && (rel.contains("/ui/") || rel.contains("/navigation/"))
        }.forEach { file ->
            val rel = relativePath(file.path)
            file.imports.map { it.name }.forEach { imp ->
                if (
                    forbiddenPrefixes.any { imp.startsWith(it) } ||
                    imp.contains(".data.repository.") ||
                    imp.contains(".data.usecases.")
                ) {
                    violations += "$rel imports forbidden symbol: $imp"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Feature UI/navigation layer violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `feature domain layer must stay pure`() {
        val forbiddenPrefixes = listOf(
            "androidx.compose.",
            "io.ktor.",
            "com.pawsaver.app.network.",
            "com.pawsaver.app.ui."
        )

        val violations = mutableListOf<String>()
        productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && rel.contains("/domain/")
        }.forEach { file ->
            val rel = relativePath(file.path)
            file.imports.map { it.name }.forEach { imp ->
                if (
                    forbiddenPrefixes.any { imp.startsWith(it) } ||
                    imp.contains(".ui.") ||
                    imp.contains(".data.repository.") ||
                    imp.contains(".data.usecases.")
                ) {
                    violations += "$rel imports forbidden symbol: $imp"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Feature domain purity violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `feature data layer must not depend on compose or ui`() {
        val violations = mutableListOf<String>()
        productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && rel.contains("/data/")
        }.forEach { file ->
            val rel = relativePath(file.path)
            file.imports.map { it.name }.forEach { imp ->
                if (
                    imp.startsWith("androidx.compose.") ||
                    imp.startsWith("com.pawsaver.app.ui.") ||
                    imp.contains(".ui.")
                ) {
                    violations += "$rel imports forbidden UI/Compose symbol: $imp"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Feature data layer violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `core modules must respect strict layer boundaries`() {
        val violations = mutableListOf<String>()
        val rules = mapOf(
            "core/common/" to listOf(
                "com.pawsaver.app.data.",
                "com.pawsaver.app.network.",
                "com.pawsaver.app.ui."
            ),
            "core/ui/" to listOf(
                "com.pawsaver.app.network."
            ),
            "core/data/" to listOf(
                "com.pawsaver.app.network.",
                "com.pawsaver.app.ui."
            ),
            "core/network/" to listOf(
                "com.pawsaver.app.ui."
            )
        )
        val featurePrefixes = listOf("auth", "adoption", "lost", "profile", "main")
            .map { "com.pawsaver.app.$it." }

        productionFiles.forEach { file ->
            val rel = relativePath(file.path)
            val matchedRule = rules.entries.firstOrNull { rel.startsWith(it.key) } ?: return@forEach
            val forbidden = matchedRule.value + featurePrefixes
            file.imports.map { it.name }.forEach { imp ->
                if (forbidden.any { imp.startsWith(it) }) {
                    violations += "$rel violates core layer boundary with import: $imp"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Core module boundary violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `sibling features must remain isolated`() {
        val violations = mutableListOf<String>()
        val allFeatures = listOf("auth", "adoption", "lost", "profile", "main")
        val isolatedFeatures = listOf("auth", "adoption", "lost", "profile")

        productionFiles.filter { relativePath(it.path).startsWith("feature/") }.forEach { file ->
            val rel = relativePath(file.path)
            val featureName = rel.removePrefix("feature/").substringBefore("/")
            val forbiddenFeatures = when {
                featureName in isolatedFeatures -> allFeatures - featureName
                featureName == "main" -> listOf("auth")
                else -> emptyList()
            }
            val forbiddenPrefixes = forbiddenFeatures.map { "com.pawsaver.app.$it." }
            file.imports.map { it.name }.forEach { imp ->
                if (forbiddenPrefixes.any { imp.startsWith(it) }) {
                    violations += "$rel violates feature isolation with import: $imp"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Cross-feature isolation violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `all feature ViewModels must extend BaseViewModel be internal and follow MVI`() {
        val viewModels = productionScope
            .classes()
            .filter {
                val rel = relativePath(it.containingFile.path)
                rel.startsWith("feature/") && !rel.contains("/build/") && !rel.contains("Test")
            }
            .withNameEndingWith("ViewModel")

        kotlinAssertTrue(viewModels.isNotEmpty(), "Expected at least one feature ViewModel")
        viewModels.assertTrue { vm ->
            val nestedNames = vm.classes(includeNested = true).map { it.name }.toSet() +
                vm.interfaces(includeNested = true).map { it.name }.toSet()
            vm.hasInternalModifier &&
                vm.parents().any { it.name.startsWith("BaseViewModel") } &&
                nestedNames.containsAll(listOf("Event", "ViewState", "Action"))
        }
    }

    @Test
    fun `all feature RepositoryImpl and UseCaseImpl classes must be internal and live in data layer`() {
        val impls = productionScope
            .classes()
            .filter {
                val rel = relativePath(it.containingFile.path)
                rel.startsWith("feature/") &&
                    !rel.contains("/build/") &&
                    !rel.contains("Test") &&
                    (it.name.endsWith("RepositoryImpl") || it.name.endsWith("UseCaseImpl"))
            }

        kotlinAssertTrue(impls.isNotEmpty(), "Expected at least one RepositoryImpl/UseCaseImpl")
        impls.assertTrue { cls ->
            cls.hasInternalModifier && relativePath(cls.containingFile.path).contains("/data/")
        }
    }

    @Test
    fun `all feature Repository and UseCase interfaces must be internal and live in domain layer`() {
        val interfaces = productionScope
            .interfaces()
            .filter {
                val rel = relativePath(it.containingFile.path)
                rel.startsWith("feature/") &&
                    !rel.contains("/build/") &&
                    !rel.contains("Test") &&
                    (it.name.endsWith("Repository") || it.name.endsWith("UseCase"))
            }

        kotlinAssertTrue(interfaces.isNotEmpty(), "Expected at least one Repository/UseCase interface")
        interfaces.assertTrue { iface ->
            iface.hasInternalModifier && relativePath(iface.containingFile.path).contains("/domain/")
        }
    }

    @Test
    fun `feature ui screens and components must not call koinInject or koinViewModel directly`() {
        val uiFiles = productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && rel.contains("/ui/")
        }

        kotlinAssertTrue(uiFiles.isNotEmpty(), "Expected feature UI files")
        uiFiles.assertFalse { file ->
            file.text.contains("koinInject") || file.text.contains("koinViewModel")
        }
    }

    @Test
    fun `every feature NavHost composable route must render its view via AppScreen and koinViewModel`() {
        val navHosts = productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && rel.contains("/navigation/") && rel.endsWith("NavHost.kt")
        }

        kotlinAssertTrue(navHosts.isNotEmpty(), "Expected at least one feature NavHost file")
        val violations = mutableListOf<String>()

        navHosts.forEach { file ->
            val rel = relativePath(file.path)
            val blocks = extractComposableBlocks(file.text)
            if (blocks.isEmpty()) {
                violations += "$rel has no composable<...> route definitions"
            }
            blocks.forEachIndexed { idx, block ->
                if (!block.contains("AppScreen(")) {
                    violations += "$rel composable #${idx + 1} does not render its view via AppScreen("
                }
                if (!block.contains("koinViewModel<")) {
                    violations += "$rel composable #${idx + 1} does not inject its ViewModel via koinViewModel<"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "NavHost AppScreen/DI violations:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `all feature Screen composables must be internal and accept ViewState instead of ViewModel`() {
        val screenSuffixes = listOf("Screen", "ScreenCompact", "ScreenExtended")
        val screens = productionScope
            .functions()
            .filter { fn ->
                val rel = relativePath(fn.containingFile.path)
                rel.startsWith("feature/") &&
                    rel.contains("/ui/") &&
                    !rel.contains("/build/") &&
                    !rel.contains("Test") &&
                    !fn.hasPrivateModifier &&
                    fn.annotations.any { it.name == "Composable" } &&
                    screenSuffixes.any { fn.name.endsWith(it) }
            }

        kotlinAssertTrue(screens.isNotEmpty(), "Expected at least one feature Screen composable")
        screens.assertTrue { fn ->
            fn.hasInternalModifier &&
                fn.parameters.any { it.name == "viewState" } &&
                fn.parameters.none { it.type.name.endsWith("ViewModel") }
        }
    }

    @Test
    fun `production code must not use GlobalScope runBlocking or println`() {
        val forbiddenTokens = listOf("GlobalScope", "runBlocking", "println(")
        val violations = mutableListOf<String>()

        productionFiles.forEach { file ->
            val rel = relativePath(file.path)
            file.text.lineSequence().forEachIndexed { idx, line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("//") || trimmed.startsWith("*")) return@forEachIndexed
                forbiddenTokens.forEach { token ->
                    if (trimmed.contains(token)) {
                        violations += "$rel:${idx + 1} uses forbidden token '$token'"
                    }
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Forbidden API usage in production code:\n${violations.joinToString("\n")}"
        )
    }

    @Test
    fun `feature ui must reuse core ui wrappers instead of raw Material3 primitives`() {
        val forbiddenImports = setOf(
            "androidx.compose.material3.Button",
            "androidx.compose.material3.OutlinedButton",
            "androidx.compose.material3.TextButton",
            "androidx.compose.material3.OutlinedTextField",
            "androidx.compose.material3.TextField",
            "androidx.compose.material3.AlertDialog",
            "androidx.compose.material3.Scaffold"
        )
        val violations = mutableListOf<String>()

        productionFiles.filter { file ->
            val rel = relativePath(file.path)
            rel.startsWith("feature/") && rel.contains("/ui/")
        }.forEach { file ->
            val rel = relativePath(file.path)
            file.imports.map { it.name }.forEach { imp ->
                if (imp in forbiddenImports) {
                    violations += "$rel imports raw Material3 component $imp instead of :core:ui App* wrapper"
                }
            }
        }

        kotlinAssertTrue(
            violations.isEmpty(),
            "Component reuse violations:\n${violations.joinToString("\n")}"
        )
    }
}
