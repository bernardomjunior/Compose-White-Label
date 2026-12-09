package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository

/** Removes a saved favorite by its [FavoriteKind] and API index. */
class RemoveFavoriteUseCase(private val repository: FavoriteRepository) :
    UseCase<RemoveFavoriteUseCase.Params, Unit> {

    data class Params(val kind: FavoriteKind, val index: String)

    override suspend fun invoke(params: Params) = repository.remove(kind = params.kind, index = params.index)
}
