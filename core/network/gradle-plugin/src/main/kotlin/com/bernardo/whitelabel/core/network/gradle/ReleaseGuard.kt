package com.bernardo.whitelabel.core.network.gradle

import org.gradle.api.Project

/** Keeps mocks out of shipped builds: `guardMockRelease` and `verifyNoMockFiles`, wired per application type. */
internal object ReleaseGuard {

    const val GUARD_TASK_NAME = "guardMockRelease"
    const val VERIFY_TASK_NAME = "verifyNoMockFiles"

    /** Compose Desktop distribution tasks (package*, create*Distributable, run*Distributable, ...). */
    private val distributionTaskName =
        Regex("(?i)^(package|create|run)\\w*(Distributable|Distribution|Deb|Rpm|Msi|Exe|Dmg|UberJar)\\w*$")

    fun register(project: Project, extension: NetworkExtension) {
        project.tasks.register(GUARD_TASK_NAME, GuardMockReleaseTask::class.java) {
            group = NetworkPlugin.TASK_GROUP
            description = "Fails when USE_MOCK_NETWORK=true. Required by release and distribution tasks."
            useMockNetwork.set(extension.useMockNetwork)
        }
        project.tasks.register(VERIFY_TASK_NAME, VerifyNoMockFilesTask::class.java) {
            group = NetworkPlugin.TASK_GROUP
            description = "Fails when the packaged release outputs contain mock files."
        }
    }

    /** Release builds fail when mocking is on; the release APK / AAB are checked once packaged. */
    fun wireAndroidApplication(project: Project) {
        project.tasks.matching { it.name == "preReleaseBuild" }.configureEach {
            dependsOn(GUARD_TASK_NAME)
        }

        val releaseOutputs = project.layout.buildDirectory.asFileTree.matching {
            include("outputs/apk/release/*.apk", "outputs/bundle/release/*.aab")
        }
        val releaseOutputTasks = project.tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }
        project.tasks.named(VERIFY_TASK_NAME, VerifyNoMockFilesTask::class.java) {
            archives.from(releaseOutputs)
            mustRunAfter(releaseOutputTasks)
        }
        releaseOutputTasks.configureEach {
            finalizedBy(VERIFY_TASK_NAME)
        }
    }

    /**
     * Distribution tasks fail when mocking is on and must not ship mock files. The distribution is built
     * from the runtime jars, so those are inspected. Compose modules without a Desktop application have
     * no distribution tasks, so nothing is wired there.
     */
    fun wireDesktopApplication(project: Project) {
        project.configurations.matching { it.name == "jvmRuntimeClasspath" }.configureEach {
            val classpath = this
            project.tasks.named(VERIFY_TASK_NAME, VerifyNoMockFilesTask::class.java) {
                archives.from(classpath.filter { it.name.endsWith(".jar") })
            }
        }
        project.tasks.matching { distributionTaskName.matches(it.name) }.configureEach {
            dependsOn(GUARD_TASK_NAME, VERIFY_TASK_NAME)
        }
    }
}
