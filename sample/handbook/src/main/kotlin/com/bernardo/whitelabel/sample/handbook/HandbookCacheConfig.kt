package com.bernardo.whitelabel.sample.handbook

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/**
 * How Android Handbook caches API responses.
 *
 * @property enabled when false nothing is read from or written to the cache (used in mock builds,
 * so mock data never shadows the real API).
 * @property timeToLive how long a cached response is used without asking the API again. A stale
 * entry is still used as a fallback when the API cannot be reached.
 */
data class HandbookCacheConfig(val enabled: Boolean = true, val timeToLive: Duration = 7.days)
