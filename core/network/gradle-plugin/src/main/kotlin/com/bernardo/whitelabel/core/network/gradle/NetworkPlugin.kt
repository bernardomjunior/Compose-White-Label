package com.bernardo.whitelabel.core.network.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/** Settings of the `whitelabel.network` plugin, available as `whitelabelNetwork { }`. */
abstract class NetworkExtension {
    /**
     * `true` when the `USE_MOCK_NETWORK` environment variable is `true` (default `false`). The only place
     * the build reads that variable: `:core:network` uses it to pick its engine.
     */
    abstract val useMockNetwork: Property<Boolean>
}

/**
 * Gradle plugin of the network library. Apply it to every module that uses the network library; it
 * works out what to do from the other plugins of the module:
 *
 * - Every module gets the `whitelabelNetwork` extension and the `guardMockRelease` / `verifyNoMockFiles` tasks.
 * - A Compose module with a `mocks/` folder gets `generateMockResources`, and the folder becomes a Compose
 *   resources directory (`files/mocks/` plus `index.json`) only when mocking is on.
 * - An Android application (`com.android.application`) runs the guard before release builds and checks
 *   the release APK / AAB afterwards.
 * - A Compose Desktop application runs both tasks before its distribution tasks.
 */
class NetworkPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val extension = project.extensions.create(EXTENSION_NAME, NetworkExtension::class.java)
        extension.useMockNetwork.convention(
            project.providers.environmentVariable(USE_MOCK_NETWORK)
                .map { it.trim().equals("true", ignoreCase = true) }
                .orElse(false),
        )

        ReleaseGuard.register(project = project, extension = extension)

        project.pluginManager.withPlugin("com.android.application") {
            ReleaseGuard.wireAndroidApplication(project)
        }
        project.pluginManager.withPlugin("org.jetbrains.compose") {
            ReleaseGuard.wireDesktopApplication(project)
            configureMockResources(project = project, extension = extension)
        }
    }

    private fun configureMockResources(project: Project, extension: NetworkExtension) {
        val mocksDirectory = project.layout.projectDirectory.dir(MOCKS_FOLDER)
        if (!mocksDirectory.asFile.isDirectory) return

        val generate = project.tasks.register(GENERATE_TASK_NAME, GenerateMockResourcesTask::class.java) {
            group = TASK_GROUP
            description = "Copies mocks/ into a Compose resources directory and generates index.json."
            this.mocksDirectory.set(mocksDirectory)
            outputDirectory.set(project.layout.buildDirectory.dir("generated/mockResources"))
        }

        // Registered only in mock builds, so no mock file ships otherwise. On the platform source sets,
        // not on commonMain: a custom directory on commonMain replaces the default composeResources folder.
        if (extension.useMockNetwork.get()) {
            val resources = project.extensions.getByType(ComposeExtension::class.java)
                .extensions.getByType(ResourcesExtension::class.java)
            MOCK_SOURCE_SETS.forEach { sourceSet ->
                resources.customDirectory(sourceSet, generate.flatMap { it.outputDirectory })
            }
        }

        // The Compose plugin's Android asset copy keeps files from earlier runs in its output. Without this,
        // mock files from a USE_MOCK_NETWORK=true build would still be packaged after switching back to live.
        project.tasks
            .matching { it.name.startsWith("copy") && it.name.endsWith("ComposeResourcesToAndroidAssets") }
            .configureEach {
                val previousOutputs = outputs.files
                doFirst { previousOutputs.forEach { it.deleteRecursively() } }
            }
    }

    companion object {
        const val EXTENSION_NAME = "whitelabelNetwork"
        const val USE_MOCK_NETWORK = "USE_MOCK_NETWORK"
        const val GENERATE_TASK_NAME = "generateMockResources"
        const val TASK_GROUP = "mocks"

        /** Folder, next to the module's build file, that holds the mock JSON files. */
        const val MOCKS_FOLDER = "mocks"

        /** Platform source sets that receive the mock files in mock builds. Add new targets here. */
        val MOCK_SOURCE_SETS = listOf("androidMain", "jvmMain")
    }
}
