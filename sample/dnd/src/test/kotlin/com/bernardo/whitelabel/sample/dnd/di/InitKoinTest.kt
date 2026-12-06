package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.network.NetworkClient
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun resolvesNetworkClientWithLiveNetworkByDefault() {
        val koin = initKoin().koin

        assertNotNull(koin.get<NetworkClient>())
    }
}
