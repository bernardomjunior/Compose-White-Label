package com.bernardo.whitelabel.buildsrc

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.plugins.ExtensionAware
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Configures the Android target of a multiplatform library (the `kotlin { android { } }` block) with the
 * project defaults. Needs the `com.android.kotlin.multiplatform.library` plugin.
 *
 * ```
 * kotlin {
 *     androidLibraryTarget(namespace = "com.bernardo.whitelabel.core.ui")
 * }
 * ```
 *
 * @param namespace Android namespace of the module.
 * @param minSdk lowest supported API level.
 * @param compileSdkVersion API level compiled against.
 * @param compileSdkMinorVersion minor API level of [compileSdkVersion].
 * @param hostTests whether the module gets Android host (unit) tests.
 * @param configure extra settings for this module, applied after the defaults.
 */
fun KotlinMultiplatformExtension.androidLibraryTarget(
    namespace: String,
    minSdk: Int = BuildVersion.MIN_SDK,
    compileSdkVersion: Int = BuildVersion.COMPILE_SDK,
    compileSdkMinorVersion: Int = BuildVersion.COMPILE_SDK_MINOR,
    hostTests: Boolean = true,
    configure: KotlinMultiplatformAndroidLibraryTarget.() -> Unit = {},
) {
    (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
        this.namespace = namespace
        compileSdk {
            version = release(compileSdkVersion) {
                minorApiLevel = compileSdkMinorVersion
            }
        }
        this.minSdk = minSdk
        if (hostTests) {
            withHostTest { }
        }
        configure()
    }
}
