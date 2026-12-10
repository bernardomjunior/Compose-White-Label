package com.bernardo.whitelabel.sample.handbook.common.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the curriculum API could not be reached on the latest request. Flips back to false as
 * soon as a request succeeds.
 */
interface OfflineStatus {
    val isOffline: StateFlow<Boolean>
}
