package com.example.unitask.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.model.UserPreferences
import com.example.unitask.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        // Unreadable settings must not block the app: fall back to the defaults.
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toUserPreferences() }
        .distinctUntilChanged()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[THEME_MODE] = themeMode.name }
    }

    override suspend fun setSelectedBookTopic(topic: String) {
        dataStore.edit { it[SELECTED_BOOK_TOPIC] = topic }
    }

    private fun Preferences.toUserPreferences() = UserPreferences(
        themeMode = ThemeMode.entries.find { it.name == this[THEME_MODE] }
            ?: UserPreferences.DEFAULT.themeMode,
        selectedBookTopic = this[SELECTED_BOOK_TOPIC] ?: UserPreferences.DEFAULT.selectedBookTopic
    )

    companion object {
        const val FILE_NAME = "user_preferences"
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val SELECTED_BOOK_TOPIC = stringPreferencesKey("selected_book_topic")
    }
}
