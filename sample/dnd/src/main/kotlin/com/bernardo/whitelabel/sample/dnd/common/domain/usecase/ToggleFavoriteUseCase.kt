package com.bernardo.whitelabel.sample.dnd.common.domain.usecase

import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository

/** Adds a favorite when it is not yet saved, or removes it otherwise. */
class ToggleFavoriteUseCase(private val repository: FavoriteRepository) :
    UseCase<ToggleFavoriteUseCase.Params, Unit> {

    data class Params(val favorite: FavoriteModel, val isFavorite: Boolean)

    override suspend fun invoke(params: Params) {
        if (params.isFavorite) {
            repository.remove(kind = params.favorite.kind, index = params.favorite.index)
        } else {
            repository.add(params.favorite)
        }
    }
}
