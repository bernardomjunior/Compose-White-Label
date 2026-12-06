import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    // Network library plugin: distribution tasks fail with USE_MOCK_NETWORK=true, and the runtime jars
    // are checked for mock files (guardMockRelease, verifyNoMockFiles).
    id("whitelabel.network")
}

kotlin {
    jvm()

    sourceSets {
        jvmMain.dependencies {
            implementation(project(":sample:dnd"))
            // Compose artifacts ship the native (Skiko) binaries of every desktop OS; packaging drops the
            // ones the target OS does not need.
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.kotlinx.coroutines.swing)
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
