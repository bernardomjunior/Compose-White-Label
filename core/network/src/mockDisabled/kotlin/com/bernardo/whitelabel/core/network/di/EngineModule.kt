package com.bernardo.whitelabel.core.network.di

import org.koin.core.module.Module

/**
 * Compiled in every build except `USE_MOCK_NETWORK=true` (see `build.gradle.kts`); the mock variant is in
 * `src/mockEnabled`. It contains no mock code: calls go to the real network.
 */
internal val engineModule: Module = platformEngineModule
