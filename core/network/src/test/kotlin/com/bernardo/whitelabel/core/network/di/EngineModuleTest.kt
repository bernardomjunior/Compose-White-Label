package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkMode
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertIsNot
import kotlin.test.assertNotNull

/** The engine that [networkModule] brings with it. Live builds only: mock builds are covered in `:sample:dnd`. */
class EngineModuleTest {

    private val supporting = module {
        single<NetworkConfig> {
            object : NetworkConfig {
                override val baseUrl = "https://api.example.com"
                override val defaultHeaders = emptyMap<String, String>()
                override val connectTimeoutMillis = 1_000L
                override val requestTimeoutMillis = 1_000L
                override val loggingEnabled = false
            }
        }
        single<AppLogger> {
            object : AppLogger {
                override fun debug(tag: String, message: String) = Unit
                override fun info(tag: String, message: String) = Unit
                override fun warn(tag: String, message: String, throwable: Throwable?) = Unit
                override fun error(tag: String, message: String, throwable: Throwable?) = Unit
            }
        }
    }

    @Test
    fun liveBuildsBindARealPlatformEngine() {
        if (NetworkMode.USE_MOCK_NETWORK) return
        val app = koinApplication { modules(networkModule, supporting) }
        try {
            assertIsNot<MockEngine>(app.koin.get<HttpClientEngine>())
            assertNotNull(app.koin.get<NetworkClient>())
        } finally {
            app.close()
        }
    }
}
