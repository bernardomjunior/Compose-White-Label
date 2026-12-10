package com.bernardo.whitelabel.sample.handbook.common.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bernardo.whitelabel.sample.handbook.common.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoryImplTest {

    @Test
    fun defaultsToSystemWhenNothingIsStored() = runTest {
        val repository = SettingsRepositoryImpl(InMemoryPreferences())

        assertEquals(expected = ThemeMode.System, actual = repository.themeMode.first())
    }

    @Test
    fun storesAndReadsBackEveryThemeMode() = runTest {
        val repository = SettingsRepositoryImpl(InMemoryPreferences())

        ThemeMode.entries.forEach { mode ->
            repository.setThemeMode(mode)
            assertEquals(expected = mode, actual = repository.themeMode.first())
        }
    }

    @Test
    fun unknownStoredValueFallsBackToSystem() = runTest {
        val store = InMemoryPreferences()
        store.edit { it[stringPreferencesKey("theme_mode")] = "Solarized" }

        assertEquals(expected = ThemeMode.System, actual = SettingsRepositoryImpl(store).themeMode.first())
    }
}

/** A [DataStore] that keeps its [Preferences] in memory. */
private class InMemoryPreferences : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}
