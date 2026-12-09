package com.bernardo.whitelabel.sample.dnd.common.domain

import kotlinx.coroutines.flow.Flow

/** What kind of entry a favorite points to. Also the key of its detail screen. */
enum class FavoriteKind { Monster, Spell }

/**
 * A saved monster or spell. Only what a list row needs is stored, so favorites show offline:
 * the full entry is loaded again when it is opened.
 *
 * @property index the API index (`goblin`, `fireball`).
 * @property level spell level (0 for a cantrip); null for monsters.
 */
data class FavoriteModel(val kind: FavoriteKind, val index: String, val name: String, val level: Int? = null)

/** Saved entries, newest first. Used by the bestiary, spellbook and favorites features. */
interface FavoriteRepository {

    fun observeAll(): Flow<List<FavoriteModel>>

    suspend fun add(favorite: FavoriteModel)

    suspend fun remove(kind: FavoriteKind, index: String)
}
