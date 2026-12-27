import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

// Fail-closed module dependency graph and repository hygiene guardrails.
abstract class VerifyModuleDependenciesTask : DefaultTask() {
    @get:Input
    abstract val allModules: SetProperty<String>

    @get:Input
    abstract val mainProjectDeps: MapProperty<String, Set<String>>

    @get:Input
    abstract val testProjectDeps: MapProperty<String, Set<String>>

    @get:Input
    abstract val apiProjectDeps: MapProperty<String, Set<String>>

    @get:Input
    abstract val buildFileContents: MapProperty<String, String>

    @TaskAction
    fun verify() {
        val allowedMainDeps: Map<String, Set<String>> = mapOf(
            ":androidApp" to setOf(":composeApp"),
            ":composeApp" to setOf(
                ":core:common",
                ":core:data",
                ":core:network",
                ":core:ui",
                ":feature:auth",
                ":feature:adoption",
                ":feature:lost",
                ":feature:profile",
                ":feature:main"
            ),
            ":core" to emptySet(),
            ":feature" to emptySet(),
            ":core:common" to emptySet(),
            ":core:data" to setOf(":core:common"),
            ":core:network" to setOf(":core:common", ":core:data"),
            ":core:ui" to setOf(":core:common", ":core:data"),
            ":feature:auth" to setOf(":core:common", ":core:data", ":core:network", ":core:ui"),
            ":feature:adoption" to setOf(":core:common", ":core:data", ":core:network", ":core:ui"),
            ":feature:lost" to setOf(":core:common", ":core:data", ":core:network", ":core:ui"),
            ":feature:profile" to setOf(":core:common", ":core:data", ":core:network", ":core:ui"),
            ":feature:main" to setOf(
                ":core:common",
                ":core:data",
                ":core:ui",
                ":feature:adoption",
                ":feature:lost",
                ":feature:profile"
            )
        )

        val allowedExtraTestDeps: Map<String, Set<String>> = emptyMap()
        val allowedApiDeps: Map<String, Set<String>> = emptyMap()

        val hardcodedCoordRegex =
            Regex("""\b(implementation|api|compileOnly|runtimeOnly)\s*\(\s*"[^"]+:[0-9][^"]*"\s*\)""")
        val errors = mutableListOf<String>()

        val registeredModules = allowedMainDeps.keys
        val actualModules = allModules.get()

        val unregistered = actualModules - registeredModules
        if (unregistered.isNotEmpty()) {
            errors += "Unregistered Gradle modules found (update gradle/guardrails.gradle.kts): ${unregistered.sorted()}"
        }

        for ((module, deps) in mainProjectDeps.get().toSortedMap()) {
            val allowed = allowedMainDeps[module] ?: continue
            val forbidden = deps - allowed - setOf(module)
            if (forbidden.isNotEmpty()) {
                errors += "Module $module has forbidden main deps: ${forbidden.sorted()} (allowed: ${allowed.sorted()})"
            }
        }

        for ((module, deps) in testProjectDeps.get().toSortedMap()) {
            val allowed = (allowedMainDeps[module] ?: continue) + (allowedExtraTestDeps[module] ?: emptySet())
            val forbidden = deps - allowed - setOf(module)
            if (forbidden.isNotEmpty()) {
                errors += "Module $module has forbidden test deps: ${forbidden.sorted()} (allowed: ${allowed.sorted()})"
            }
        }

        for ((module, deps) in apiProjectDeps.get().toSortedMap()) {
            val allowed = allowedApiDeps[module] ?: emptySet()
            val forbidden = deps - allowed
            if (forbidden.isNotEmpty()) {
                errors += "Module $module exposes forbidden api() deps: ${forbidden.sorted()} (use implementation())"
            }
        }

        for ((module, content) in buildFileContents.get().toSortedMap()) {
            content.lineSequence().forEachIndexed { idx, line ->
                val trimmed = line.trim()
                if (!trimmed.startsWith("//") && hardcodedCoordRegex.containsMatchIn(trimmed)) {
                    errors += "Module $module build.gradle.kts:${idx + 1} has hardcoded version: $trimmed"
                }
            }
        }

        if (errors.isNotEmpty()) {
            throw GradleException(
                buildString {
                    appendLine("Module dependency graph guardrail violations (${errors.size}):")
                    errors.forEach { appendLine("  - $it") }
                }
            )
        }
    }
}

abstract class VerifyGuardrailHygieneTask : DefaultTask() {
    @get:Input
    abstract val rootDirPath: Property<String>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceFiles: ConfigurableFileCollection

    @TaskAction
    fun verify() {
        val rootDir = File(rootDirPath.get())
        val errors = mutableListOf<String>()
        val files = sourceFiles.files.filter { it.isFile }.sortedBy { it.path }

        val baseStringsFiles = files.filter {
            it.invariantSeparatorsPath.endsWith("/composeResources/values/strings.xml")
        }
        val xmlFactory = DocumentBuilderFactory.newInstance()
        for (enFile in baseStringsFiles) {
            val relEn = enFile.relativeTo(rootDir).invariantSeparatorsPath
            val hyFile = File(enFile.parentFile.parentFile, "values-hy/strings.xml")
            if (!hyFile.exists()) {
                errors += "Missing Armenian file for $relEn (${hyFile.relativeTo(rootDir).invariantSeparatorsPath})"
                continue
            }
            val enKeys = readStringKeys(xmlFactory, enFile)
            val hyKeys = readStringKeys(xmlFactory, hyFile)
            val missingInHy = (enKeys - hyKeys).sorted()
            val extraInHy = (hyKeys - enKeys).sorted()
            if (missingInHy.isNotEmpty()) {
                errors += "Missing Armenian keys in ${hyFile.relativeTo(rootDir).invariantSeparatorsPath}: $missingInHy"
            }
            if (extraInHy.isNotEmpty()) {
                errors += "Orphan Armenian keys in ${hyFile.relativeTo(rootDir).invariantSeparatorsPath}: $extraInHy"
            }
        }

        val secretExtensions = setOf("kt", "kts", "xml", "json", "yml", "yaml", "properties")
        val secretPatterns = listOf(
            Regex("""sk_live_[A-Za-z0-9]{16,}"""),
            Regex("""sk_test_[A-Za-z0-9]{16,}"""),
            Regex("""AIza[0-9A-Za-z_-]{30,}"""),
            Regex("""ghp_[A-Za-z0-9]{20,}"""),
            Regex("""github_pat_[A-Za-z0-9_]{20,}"""),
            Regex("""AKIA[0-9A-Z]{16}"""),
            Regex("""-----BEGIN [A-Z ]*PRIVATE KEY-----"""),
            Regex("""Bearer\s+[A-Za-z0-9._-]{20,}""")
        )
        for (file in files) {
            val relPath = file.relativeTo(rootDir).invariantSeparatorsPath
            if (relPath == "gradle/guardrails.gradle.kts") continue
            if (file.extension.lowercase() !in secretExtensions) continue
            file.readLines().forEachIndexed { idx, line ->
                if (secretPatterns.any { it.containsMatchIn(line) }) {
                    errors += "Potential hardcoded secret at $relPath:${idx + 1}. Never commit API keys or tokens."
                }
            }
        }

        val forbiddenSuppressRules = listOf(
            "MagicNumber",
            "ComplexCondition",
            "CyclomaticComplexMethod",
            "LongMethod",
            "LongParameterList",
            "TooManyFunctions",
            "ForbiddenImport",
            "ForbiddenMethodCall",
            "WildcardImport",
            "SwallowedException",
            "TooGenericExceptionCaught",
            "GlobalCoroutineUsage",
            "MaxLineLength",
            "ktlint",
            "all"
        )
        val suppressAnnotationRegex = Regex("""@(file:)?Suppress(Warnings)?\(([^)]*)\)""")
        val inlineBypassRegex = Regex("""(//\s*detekt:|//\s*ktlint-disable|//\s*spotless:off|/\*\s*ktlint-disable)""")
        for (file in files) {
            val relPath = file.relativeTo(rootDir).invariantSeparatorsPath
            if (file.extension != "kt" || relPath.endsWith("ArchitectureGuardrailsTest.kt")) continue
            val content = file.readText()
            suppressAnnotationRegex.findAll(content).forEach { match ->
                val args = match.groupValues[3]
                val hit = forbiddenSuppressRules.firstOrNull { rule ->
                    Regex(""""[^"]*\b$rule\b[^"]*"""").containsMatchIn(args)
                }
                if (hit != null) {
                    val lineNum = content.substring(0, match.range.first).count { it == '\n' } + 1
                    errors += "Forbidden suppression '$hit' at $relPath:$lineNum. Fix the underlying violation."
                }
            }
            content.lineSequence().forEachIndexed { idx, line ->
                if (inlineBypassRegex.containsMatchIn(line)) {
                    errors += "Forbidden inline bypass at $relPath:${idx + 1}: ${line.trim()}"
                }
            }
        }

        val hexColorRegex = Regex("""Color\(0x[0-9A-Fa-f]{6,8}\)""")
        for (file in files) {
            if (file.extension != "kt") continue
            val relPath = file.relativeTo(rootDir).invariantSeparatorsPath
            if (
                relPath.contains("/theme/") ||
                relPath.contains("/icons/") ||
                relPath.contains("/vectors/") ||
                relPath.endsWith("Logo.kt") ||
                relPath.contains("Test/") ||
                relPath.contains("Test.kt")
            ) {
                continue
            }
            val nonPreviewHits = countNonPreviewHexColors(file.readLines(), hexColorRegex)
            if (nonPreviewHits > 0) {
                errors += "Hardcoded Color(0x...) ($nonPreviewHits) in $relPath. Use MaterialTheme.colorScheme."
            }
        }

        val blockCommentRegex = Regex("""/\*[\s\S]*?\*/""")
        for (file in files) {
            if (file.extension != "kt") continue
            val relPath = file.relativeTo(rootDir).invariantSeparatorsPath
            val content = file.readText()
            val multiLineBlocks = blockCommentRegex.findAll(content).count { it.value.contains('\n') }
            if (multiLineBlocks > 0) {
                errors += "Multi-line comment block ($multiLineBlocks) in $relPath. Use single one-line // or none."
            }

            var streak = 0
            var streakStart = 0
            content.lineSequence().forEachIndexed { idx, line ->
                if (line.trim().startsWith("//")) {
                    if (streak == 0) streakStart = idx + 1
                    streak++
                    if (streak == 2) {
                        errors += "Consecutive // comments at $relPath:$streakStart. Keep to one line or remove."
                    }
                } else {
                    streak = 0
                }
            }
        }

        val rawMaterialImportRegex =
            Regex("""^import\s+androidx\.compose\.material3\.(Button|OutlinedButton|TextButton|OutlinedTextField|TextField|AlertDialog|Scaffold)$""")
        for (file in files) {
            if (file.extension != "kt") continue
            val relPath = file.relativeTo(rootDir).invariantSeparatorsPath
            if (!relPath.startsWith("feature/") || !relPath.contains("/ui/")) continue
            file.readLines().forEachIndexed { idx, line ->
                val trimmed = line.trim()
                val match = rawMaterialImportRegex.matchEntire(trimmed)
                if (match != null) {
                    val component = match.groupValues[1]
                    errors += "Raw Material3 '$component' at $relPath:${idx + 1}. Reuse :core:ui App* wrapper instead."
                }
            }
        }

        if (errors.isNotEmpty()) {
            throw GradleException(
                buildString {
                    appendLine("Guardrail hygiene violations (${errors.size}):")
                    errors.forEach { appendLine("  - $it") }
                }
            )
        }
    }

    private fun readStringKeys(factory: DocumentBuilderFactory, file: File): Set<String> {
        val doc = factory.newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val keys = mutableSetOf<String>()
        for (i in 0 until nodes.length) {
            val name = nodes.item(i).attributes?.getNamedItem("name")?.nodeValue
            if (!name.isNullOrBlank()) keys += name
        }
        return keys
    }

    private fun countNonPreviewHexColors(lines: List<String>, hexRegex: Regex): Int {
        var count = 0
        var sawPreviewAnnotation = false
        var insidePreviewFunction = false
        var braceDepth = 0

        for (line in lines) {
            val trimmed = line.trim()
            if (!insidePreviewFunction) {
                if (trimmed.startsWith("@Preview")) {
                    sawPreviewAnnotation = true
                } else if (sawPreviewAnnotation && Regex("""\bfun\s+""").containsMatchIn(trimmed)) {
                    insidePreviewFunction = true
                    braceDepth = trimmed.count { it == '{' } - trimmed.count { it == '}' }
                    sawPreviewAnnotation = false
                    if (braceDepth <= 0 && !trimmed.contains('{')) {
                        braceDepth = 0
                    } else if (braceDepth <= 0) {
                        insidePreviewFunction = false
                    }
                    continue
                } else if (trimmed.isNotEmpty() && !trimmed.startsWith("@") && !trimmed.startsWith("//")) {
                    sawPreviewAnnotation = false
                }
            } else {
                val opens = trimmed.count { it == '{' }
                val closes = trimmed.count { it == '}' }
                if (braceDepth == 0 && opens == 0) {
                    continue
                }
                braceDepth += opens - closes
                if (braceDepth <= 0) {
                    insidePreviewFunction = false
                    braceDepth = 0
                }
                continue
            }

            if (!trimmed.startsWith("//")) {
                count += hexRegex.findAll(line).count()
            }
        }
        return count
    }
}

val registeredSubprojects = subprojects.map { it.path }.toSet()
val mainDepsMap = mutableMapOf<String, Set<String>>()
val testDepsMap = mutableMapOf<String, Set<String>>()
val apiDepsMap = mutableMapOf<String, Set<String>>()
val buildFilesMap = mutableMapOf<String, String>()

val verifyDepsTask = tasks.register<VerifyModuleDependenciesTask>("verifyModuleDependencies") {
    group = "verification"
    description = "Enforces the fail-closed Gradle module dependency graph and forbids inline dependency versions."
    allModules.set(registeredSubprojects)
}

gradle.projectsEvaluated {
    val mainConfigPattern = Regex(
        """^(commonMain|androidMain|iosMain|iosArm64Main|iosSimulatorArm64Main|main)?(implementation|api|compileOnly|runtimeOnly)$""",
        RegexOption.IGNORE_CASE
    )
    val apiConfigPattern = Regex(
        """^(commonMain|androidMain|iosMain|iosArm64Main|iosSimulatorArm64Main|main)?api$""",
        RegexOption.IGNORE_CASE
    )
    val testConfigPattern = Regex("""(Test|test)(Implementation|Api|CompileOnly|RuntimeOnly)$""")

    subprojects.forEach { sp ->
        val mainDeps = mutableSetOf<String>()
        val testDeps = mutableSetOf<String>()
        val apiDeps = mutableSetOf<String>()

        sp.configurations.forEach { config ->
            val projectDeps = config.dependencies
                .filterIsInstance<ProjectDependency>()
                .map { it.path }
            if (projectDeps.isEmpty()) return@forEach

            val name = config.name
            if (testConfigPattern.containsMatchIn(name)) {
                testDeps += projectDeps
            } else if (mainConfigPattern.matches(name)) {
                mainDeps += projectDeps
                if (apiConfigPattern.matches(name)) {
                    apiDeps += projectDeps
                }
            }
        }

        mainDepsMap[sp.path] = mainDeps
        testDepsMap[sp.path] = testDeps
        apiDepsMap[sp.path] = apiDeps
        if (sp.buildFile.exists()) {
            buildFilesMap[sp.path] = sp.buildFile.readText()
        }
    }

    verifyDepsTask.configure {
        mainProjectDeps.set(mainDepsMap.toMap())
        testProjectDeps.set(testDepsMap.toMap())
        apiProjectDeps.set(apiDepsMap.toMap())
        buildFileContents.set(buildFilesMap.toMap())
    }
}

tasks.register<VerifyGuardrailHygieneTask>("verifyGuardrailHygiene") {
    group = "verification"
    description = "Checks EN/HY parity, secrets, bypasses, hex colors, comments, and :core:ui component reuse."
    rootDirPath.set(layout.projectDirectory.asFile.absolutePath)
    sourceFiles.from(
        fileTree(layout.projectDirectory) {
            include(
                "androidApp/**",
                "composeApp/**",
                "core/**",
                "feature/**",
                "gradle/**",
                "config/**"
            )
            exclude(
                "**/build/**",
                "**/.gradle/**",
                "**/.idea/**"
            )
        }
    )
}

tasks.register("installGitHooks") {
    group = "guardrails"
    description = "Configures git core.hooksPath to .githooks and marks hook scripts executable."
    val repoDir = layout.projectDirectory.asFile
    doLast {
        val gitDir = File(repoDir, ".git")
        val hooksDir = File(repoDir, ".githooks")
        if (!gitDir.exists() || !hooksDir.exists()) {
            logger.lifecycle("Skipping installGitHooks: .git or .githooks not found.")
            return@doLast
        }
        hooksDir.listFiles()?.forEach { file ->
            if (file.isFile) {
                file.setExecutable(true)
            }
        }
        val proc = ProcessBuilder("git", "config", "core.hooksPath", ".githooks")
            .directory(repoDir)
            .inheritIO()
            .start()
        val exitCode = proc.waitFor()
        if (exitCode != 0) {
            throw GradleException("Failed to configure git core.hooksPath (exit code $exitCode)")
        }
        logger.lifecycle("Installed git hooks from .githooks/")
    }
}

tasks.register("guardrailsCheck") {
    group = "verification"
    description = "Runs the complete PawSaver guardrail suite (architecture, static analysis, formatting, hygiene, tests)."
    dependsOn(
        "verifyModuleDependencies",
        "verifyGuardrailHygiene",
        "spotlessCheck",
        "detekt",
        ":composeApp:testAndroidHostTest"
    )
}
