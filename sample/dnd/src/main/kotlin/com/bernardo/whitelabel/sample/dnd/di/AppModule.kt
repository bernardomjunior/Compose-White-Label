package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.packagedMockFileSource
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.theme.DndBrandConfig
import com.bernardo.whitelabel.sample.dnd.theme.SampleBrand
import org.koin.dsl.module

/** Koin bindings of the app's startup: the brand, the network configuration built from it, and the mock files. */
internal val appModule = module {
    single<DndBrandConfig> { SampleBrand }
    single<BrandConfig> { get<DndBrandConfig>() }
    single<NetworkConfig> { BrandNetworkConfig() }
    // This project's mocks/ folder, packaged by the whitelabel.network plugin. Only read in mock builds.
    single<MockFileSource> { packagedMockFileSource(Res::readBytes) }
}
