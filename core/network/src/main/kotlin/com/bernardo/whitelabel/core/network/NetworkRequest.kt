package com.bernardo.whitelabel.core.network

/**
 * Description of an HTTP call, independent from the HTTP library that executes it.
 *
 * @property method HTTP verb.
 * @property baseUrl Server the call goes to, for example `https://api.example.com/v1`.
 * @property path Path joined to [baseUrl]. Always a path, never a full URL.
 * @property headers Headers for this call, added to [NetworkConfig.defaultHeaders].
 * @property queryParams Query parameters appended to the URL.
 * @property body Request body, or null for none.
 * @property timeoutMillis Overrides [NetworkConfig.requestTimeoutMillis] for this call when set.
 */
data class NetworkRequest(
    val method: HttpMethod,
    val baseUrl: String,
    val path: String,
    val headers: Map<String, String> = emptyMap(),
    val queryParams: Map<String, String> = emptyMap(),
    val body: NetworkBody? = null,
    val timeoutMillis: Long? = null,
)
