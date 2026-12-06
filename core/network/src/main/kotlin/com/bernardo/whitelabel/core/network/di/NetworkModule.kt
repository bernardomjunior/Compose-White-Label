package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkMode
import com.bernardo.whitelabel.core.network.RequestInterceptor
import com.bernardo.whitelabel.core.network.internal.KtorNetworkClient
import com.bernardo.whitelabel.core.network.internal.createHttpClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * Binds [NetworkClient] and the engine it runs on. The engine is chosen at build time
 * (see [NetworkMode]): the platform engine, or the mock engine in mock builds.
 *
 * It needs these bindings from elsewhere:
 * - [com.bernardo.whitelabel.core.network.NetworkConfig]: provided by the app / brand layer.
 * - [com.bernardo.whitelabel.core.common.logging.AppLogger]: provided by `commonModule`.
 * - In mock builds only, a [com.bernardo.whitelabel.core.network.MockFileSource] (see `packagedMockFileSource`).
 *
 * Every [RequestInterceptor] bound in Koin is applied, in registration order.
 */
val networkModule = module {
    includes(engineModule)

    single<NetworkClient> {
        KtorNetworkClient(
            client = createHttpClient(engine = get(), config = get(), logger = get()),
            config = get(),
            interceptors = getAll<RequestInterceptor>(),
            json = Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            },
        )
    }
}
