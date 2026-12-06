package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.network.NetworkConfig

/** [NetworkConfig] of the sample. */
internal class BrandNetworkConfig : NetworkConfig {
    override val defaultHeaders: Map<String, String> = emptyMap()
    override val connectTimeoutMillis: Long = 10_000
    override val requestTimeoutMillis: Long = 30_000
    override val loggingEnabled: Boolean = true
}
