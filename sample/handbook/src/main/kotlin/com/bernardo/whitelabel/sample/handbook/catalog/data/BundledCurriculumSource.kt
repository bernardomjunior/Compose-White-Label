package com.bernardo.whitelabel.sample.handbook.catalog.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

internal const val BUNDLED_CURRICULUM_PATH = "files/curriculum/bundle.json"

/**
 * Provides an offline baseline curriculum packaged as an app resource so learners can read lessons
 * even before the remote backend has been reached once.
 */
internal fun interface BundledCurriculumSource {
    suspend fun load(): BundledCurriculumResponse?
}

/** Loads and caches [BUNDLED_CURRICULUM_PATH] from Compose Multiplatform resources. */
internal class ResourceBundledCurriculumSource(private val readBytes: suspend (String) -> ByteArray) :
    BundledCurriculumSource {

    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()
    private var loaded = false
    private var cached: BundledCurriculumResponse? = null

    @Suppress("TooGenericExceptionCaught")
    override suspend fun load(): BundledCurriculumResponse? = lock.withLock {
        if (loaded) return@withLock cached
        loaded = true
        cached = try {
            val raw = readBytes(BUNDLED_CURRICULUM_PATH).decodeToString()
            json.decodeFromString(deserializer = BundledCurriculumResponse.serializer(), string = raw)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        cached
    }
}
