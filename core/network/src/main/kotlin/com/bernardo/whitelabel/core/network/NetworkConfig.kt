package com.bernardo.whitelabel.core.network

/**
 * Network settings. Implemented by the brand configuration layer so this module
 * never hardcodes headers or keys. The server a call goes to is not here: every call passes its own
 * `baseUrl` (see [NetworkClient]).
 */
interface NetworkConfig {
    /** Headers added to every request. Per-request headers win on conflict. */
    val defaultHeaders: Map<String, String>

    val connectTimeoutMillis: Long

    val requestTimeoutMillis: Long

    val loggingEnabled: Boolean
}
