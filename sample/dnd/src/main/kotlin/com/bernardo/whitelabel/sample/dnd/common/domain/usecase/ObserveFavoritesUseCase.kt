package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.Flow

/** Observes all saved favorites, newest first. */
class ObserveFavoritesUseCase(private val repository: FavoriteRepository) : FlowUseCase<Unit, List<FavoriteModel>> {
    override fun invoke(params: Unit): Flow<List<FavoriteModel>> = repository.observeAll()
}
