package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.FlowUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Observes the API indexes saved as favorites of a given [FavoriteKind]. */
class ObserveFavoriteIndexesUseCase(private val repository: FavoriteRepository) :
    FlowUseCase<FavoriteKind, Set<String>> {
    override fun invoke(params: FavoriteKind): Flow<Set<String>> =
        repository.observeAll().map { favorites -> favorites.filter { it.kind == params }.map { it.index }.toSet() }
}
