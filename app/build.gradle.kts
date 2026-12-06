import com.bernardo.whitelabel.buildsrc.BuildVersion

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Network library plugin: release builds fail with USE_MOCK_NETWORK=true, and the release APK / AAB
    // are checked for mock files (guardMockRelease, verifyNoMockFiles).
    id("whitelabel.network")
}

android {
    namespace = "com.bernardo.whitelabel"
    compileSdk {
        version = release(BuildVersion.COMPILE_SDK) {
            minorApiLevel = BuildVersion.COMPILE_SDK_MINOR
        }
    }

    defaultConfig {
        applicationId = "com.bernardo.whitelabel"
        minSdk = BuildVersion.MIN_SDK
        targetSdk = BuildVersion.TARGET_SDK
        versionCode = BuildVersion.VERSION_CODE
        versionName = BuildVersion.VERSION_NAME
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":sample:dnd"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.android)
    // Lets Android Studio render the @Preview functions of :sample:dnd.
    debugImplementation(libs.compose.tooling)
}
