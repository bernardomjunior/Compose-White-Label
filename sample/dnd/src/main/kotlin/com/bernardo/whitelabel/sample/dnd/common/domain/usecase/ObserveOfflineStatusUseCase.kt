package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.OfflineStatus
import kotlinx.coroutines.flow.StateFlow

/** Observes whether the app is currently offline. */
class ObserveOfflineStatusUseCase(private val offlineStatus: OfflineStatus) : FlowUseCase<Unit, Boolean> {
    override fun invoke(params: Unit): StateFlow<Boolean> = offlineStatus.isOffline

    operator fun invoke(): StateFlow<Boolean> = invoke(Unit)
}
