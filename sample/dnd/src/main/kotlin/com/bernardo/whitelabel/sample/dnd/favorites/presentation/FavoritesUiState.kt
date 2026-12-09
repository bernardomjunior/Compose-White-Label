package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteModel

/** Everything the favorites list screen shows. */
sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState

    /** @param monsterImages picture URL by monster index, for the monsters that have one. */
    data class Content(
        val monsters: List<FavoriteModel>,
        val spells: List<FavoriteModel>,
        val monsterImages: Map<String, String> = emptyMap(),
    ) : FavoritesUiState
}

sealed interface FavoritesAction {
    data class Remove(val favorite: FavoriteModel) : FavoritesAction

    /** A monster row came into view, so its picture is needed. */
    data class MonsterShown(val index: String) : FavoritesAction
}

/** The key that identifies a favorite in the list-detail layout: `Monster/goblin`. */
internal fun FavoriteModel.key(): String = "${kind.name}/$index"

/** Inverse of [key], or null for a malformed key. */
internal fun parseFavoriteKey(key: String): Pair<FavoriteKind, String>? {
    val kind = FavoriteKind.entries.firstOrNull { key.startsWith("${it.name}/") } ?: return null
    return kind to key.removePrefix("${kind.name}/")
}
