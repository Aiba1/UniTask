package com.example.unitask.domain.repository

import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/** Settings stored on the device. Setters throw [java.io.IOException] when the value cannot be saved. */
interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setSelectedBookTopic(topic: String)
}
