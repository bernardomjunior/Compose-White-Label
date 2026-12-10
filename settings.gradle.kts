pluginManagement {
    // Gradle plugin of the network library (`whitelabel.network`).
    includeBuild("core/network/gradle-plugin") {
        name = "network-gradle-plugin"
    }
    // Shared build logic (extensions and SDK constants for the build scripts). Gradle reserves the
    // name "buildSrc", so the included build gets another one.
    includeBuild("core/buildSrc") {
        name = "core-build-src"
    }
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Compose White Label"
include(":app")
include(":desktopApp")
include(":core:brand")
include(":core:common")
include(":core:ui")
include(":sample:dnd")
include(":sample:handbook")
include(":core:network")
include(":core:network-mock")
