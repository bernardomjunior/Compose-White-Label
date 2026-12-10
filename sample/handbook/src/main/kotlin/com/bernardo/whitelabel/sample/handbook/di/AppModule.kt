package com.bernardo.whitelabel.sample.handbook.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.packagedMockFileSource
import com.bernardo.whitelabel.sample.handbook.generated.resources.Res
import com.bernardo.whitelabel.sample.handbook.theme.HandbookBrand
import com.bernardo.whitelabel.sample.handbook.theme.HandbookBrandConfig
import org.koin.dsl.module

/** Koin bindings of the app's startup: the brand, the network configuration, and the mock files. */
internal val appModule = module {
    single<HandbookBrandConfig> { HandbookBrand }
    single<BrandConfig> { get<HandbookBrandConfig>() }
    single<NetworkConfig> { BrandNetworkConfig() }
    // This module's mocks/ folder, packaged by the whitelabel.network plugin. Only read in mock builds.
    single<MockFileSource> { packagedMockFileSource(Res::readBytes) }
}
