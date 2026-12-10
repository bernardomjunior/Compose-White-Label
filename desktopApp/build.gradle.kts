import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    // Network library plugin: distribution tasks fail with USE_MOCK_NETWORK=true, and the runtime jars
    // are checked for mock files (guardMockRelease, verifyNoMockFiles).
    id("whitelabel.network")
}

val selectedSample = providers.gradleProperty("whitelabel.sample").orElse("handbook").get()
require(selectedSample in setOf("dnd", "handbook")) {
    "Unknown whitelabel.sample '$selectedSample'. Expected one of: dnd, handbook."
}

kotlin {
    jvm()

    sourceSets {
        jvmMain {
            kotlin.srcDir("src/samples/$selectedSample/kotlin")
            dependencies {
                implementation(project(":core:brand"))
                implementation(project(":sample:$selectedSample"))
                // Compose artifacts ship the native (Skiko) binaries of every desktop OS; packaging drops the
                // ones the target OS does not need.
                implementation(libs.compose.runtime)
                implementation(libs.compose.ui)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.bernardo.whitelabel.desktop.MainKt"

        nativeDistributions {
            // Linux: Deb, Rpm. Windows: Msi, Exe (Windows installers can only be built on Windows).
            targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.Msi, TargetFormat.Exe)
            packageName = "white-label"
            packageVersion = "1.0.0"
        }
    }
}
