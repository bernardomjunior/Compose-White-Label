package com.bernardo.whitelabel.core.network

/**
 * How this build answers network calls, fixed at build time from `USE_MOCK_NETWORK`.
 * This is the live variant (`src/mockDisabled`); the mock variant is in `src/mockEnabled`.
 */
object NetworkMode {
    /** `true` when calls are answered from the project's mock files. */
    const val USE_MOCK_NETWORK: Boolean = false
}
