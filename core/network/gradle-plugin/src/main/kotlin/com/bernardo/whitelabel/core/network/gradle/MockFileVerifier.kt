package com.bernardo.whitelabel.core.network.gradle

import java.io.File
import java.util.zip.ZipFile

/**
 * Finds mock files inside packaged outputs (APK, AAB, jar). Compose resources put the mock files
 * (and the generated `index.json`) under a `files/mocks/` folder, so any entry containing that
 * folder is a violation.
 */
object MockFileVerifier {

    /** Folder (inside the packaged resources) where mock files and `index.json` end up. */
    const val FORBIDDEN_FOLDER = MockResources.RESOURCE_FOLDER + "/"

    /** Returns the entries of [archive] that are mock files. A missing file has none; a non-zip file throws. */
    fun findViolations(archive: File): List<String> {
        if (!archive.isFile) return emptyList()
        return ZipFile(archive).use { zip ->
            zip.entries().asSequence()
                .map { it.name }
                .filter { FORBIDDEN_FOLDER in it }
                .sorted()
                .toList()
        }
    }
}
