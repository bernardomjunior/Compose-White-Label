package com.bernardo.whitelabel.sample.handbook.di

import com.bernardo.whitelabel.core.common.di.commonModule
import com.bernardo.whitelabel.core.network.NetworkMode
import com.bernardo.whitelabel.core.network.di.networkModule
import com.bernardo.whitelabel.sample.handbook.HandbookCacheConfig
import com.bernardo.whitelabel.sample.handbook.handbookModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

/**
 * Shared Koin startup, called once by every platform entry point. The network module picks the live
 * or mock engine itself, from the build's `USE_MOCK_NETWORK` value.
 *
 * @param extraModules bindings supplied by the platform entry point.
 */
fun initKoin(extraModules: List<org.koin.core.module.Module> = emptyList()): KoinApplication = startKoin {
    modules(
        commonModule,
        networkModule,
        appModule,
        // Mock responses must never be cached, or they would shadow the real API later.
        handbookModule(HandbookCacheConfig(enabled = !NetworkMode.USE_MOCK_NETWORK)),
    )
    modules(extraModules)
}
