import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    // Puts core/buildSrc (androidLibraryTarget, AndroidSdk, ...) on every module's build script classpath.
    id("whitelabel.build-src") apply false
}

// Source folders of the multiplatform modules drop the "Main" suffix. Only the folders change:
// source sets keep their Gradle names.
//   commonMain -> src/main, commonTest -> src/test
//   androidMain -> src/android, jvmMain -> src/jvm (and so on for new targets)
//   other source sets (jvmTest, ...) keep a folder with their own name
// Compose resources do not follow this by themselves: a module that has them registers
// src/main/composeResources in its build file.
subprojects {
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.configureEach {
                val folder = when (name) {
                    "commonMain" -> "main"
                    "commonTest" -> "test"
                    else -> name.removeSuffix("Main")
                }
                kotlin.setSrcDirs(listOf("src/$folder/kotlin"))
                resources.setSrcDirs(listOf("src/$folder/resources"))
            }
        }
    }
}

// Static analysis for every module (`make lint`, `make format`).
//   ktlint: formatting, configured in .editorconfig, plus the Compose rules (io.nlopez.compose.rules).
//   detekt: code smells, configured in config/detekt/detekt.yml on top of the default rules.
// Both read the whole src/ folder, so they follow the renamed source folders above.
// Inside `subprojects`, `libs` would resolve against each module, so the root catalog values are read here.
val ktlintVersion = libs.versions.ktlint.cli
val composeRulesKtlint = libs.compose.rules.ktlint
subprojects {
    pluginManager.apply("org.jlleitschuh.gradle.ktlint")
    pluginManager.apply("dev.detekt")

    extensions.configure<KtlintExtension> {
        version.set(ktlintVersion)
        // Generated sources (Compose resources, KSP) are added to the source sets but are not ours to lint.
        filter {
            exclude { it.file.invariantSeparatorsPath.contains("/build/") }
        }
    }
    dependencies {
        add("ktlintRuleset", composeRulesKtlint)
    }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        parallel.set(true)
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom(fileTree("src") { include("**/*.kt", "**/*.kts") })
    }
    // The type-resolved tasks (detektMainJvm, ...) also see generated sources (Compose resources, KSP).
    // Glob patterns are relative to each source root (generated roots live under build/), so the
    // check is on the absolute path.
    tasks.withType<Detekt>().configureEach {
        exclude { it.file.invariantSeparatorsPath.contains("/build/") }
    }
}
