import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.FailOnSeverity

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.serialization) apply false
    alias(libs.plugins.buildkonfig) apply false
    alias(libs.plugins.spotless)
    alias(libs.plugins.detekt)
}

spotless {
    kotlin {
        target("**/*.kt")
        targetExclude("**/build/**")
        ktlint().editorConfigOverride(
            mapOf(
                "ktlint_code_style" to "android_studio",
                "ktlint_standard_no-unused-imports" to "enabled",
                "ktlint_standard_function-naming" to "disabled",
                "ktlint_standard_backing-property-naming" to "disabled",
                "trailing-comma-on-call-site" to true,
                "trailing-comma-on-declaration-site" to true,
                "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
                "ktlint_standard_annotation" to "disabled",
                "max_line_length" to 120,
                "indent_size" to 4
            )
        )
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktlint().editorConfigOverride(
            mapOf(
                "ktlint_code_style" to "android_studio",
                "ktlint_standard_function-naming" to "disabled",
                "ij_kotlin_allow_trailing_comma_on_call_site" to false,
                "ktlint_standard_annotation" to "disabled",
                "max_line_length" to 120,
                "indent_size" to 4
            )
        )
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$projectDir/config/detekt/detekt.yml"))
    failOnSeverity.set(FailOnSeverity.Warning)
    source.setFrom(files("androidApp/src", "composeApp/src", "core", "feature"))
    parallel = true
    ignoreFailures = false
}

val detektExcludes = listOf(
    "**/build/**",
    "**/src/*Test/**",
    "**/androidHostTest/**",
    "**/commonTest/**",
    "**/androidTest/**",
    "**/iosTest/**",
    "**/test/**"
)

tasks.withType<Detekt>().configureEach {
    exclude(detektExcludes)
}

apply(from = "gradle/guardrails.gradle.kts")
