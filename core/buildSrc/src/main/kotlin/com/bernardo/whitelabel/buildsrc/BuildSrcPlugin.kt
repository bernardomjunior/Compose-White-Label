package com.bernardo.whitelabel.buildsrc

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Does nothing by itself. Declaring it in the root build.gradle.kts (`apply false`) puts this build's
 * classes on the build script classpath of every module, so they can use [BuildVersion] and the extension
 * functions (for example [androidLibraryTarget]) without applying anything.
 */
class BuildSrcPlugin : Plugin<Project> {
    override fun apply(target: Project) = Unit
}
