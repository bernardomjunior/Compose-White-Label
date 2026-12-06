// Shared build logic for the modules' build.gradle.kts files (extension functions and SDK constants).
// Gradle only picks up a `buildSrc` folder at the root of a build, so this one is an included build
// (see the root settings.gradle.kts) and reaches the build scripts through the `whitelabel.build-src`
// plugin applied in the root build.gradle.kts.
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "core-build-src"
