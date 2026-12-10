import com.bernardo.whitelabel.buildsrc.androidLibraryTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    // Packages mocks/ as Compose resources in mock builds (network library plugin).
    id("whitelabel.network")
}

kotlin {
    androidLibraryTarget(namespace = "com.bernardo.whitelabel.sample.handbook") {
        // Needed by Compose resources (strings, drawables, and the mock files in mock builds).
        androidResources {
            enable = true
        }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:brand"))
            implementation(project(":core:network"))
            implementation(project(":core:ui"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.tooling.preview)
            implementation(libs.kotlinx.coroutines.core)
            // api: initKoin exposes Koin types (extraModules), so entry points need them on their classpath.
            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            // Local preferences storage (theme mode, study preferences).
            implementation(libs.datastore.preferences.core)
            // Images: Coil 3 loads over the Ktor client.
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
        androidMain.dependencies {
            // androidContext() gives the platform storage code the application context.
            implementation(libs.koin.android)
            // The Ktor engine Coil uses (same engine as :core:network).
            implementation(libs.ktor.client.okhttp)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

dependencies {
    // Lets Android Studio render the @Preview functions of this module.
    androidRuntimeClasspath(libs.compose.tooling)
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.bernardo.whitelabel.sample.handbook.generated.resources"

    // Strings and drawables live in src/main/, like the shared code (see the root build file).
    customDirectory(
        sourceSetName = "commonMain",
        directoryProvider = provider { layout.projectDirectory.dir("src/main/composeResources") },
    )
}
