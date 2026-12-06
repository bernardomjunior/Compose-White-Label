// Gradle plugin of the network library (plugin id `whitelabel.network`). It is an included build
// (see the root settings.gradle.kts), so it is compiled before any build script that applies it.
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "network-gradle-plugin"
