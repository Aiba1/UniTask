package com.example.unitask.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val themeMode: ThemeMode,
    val selectedBookTopic: String
) {
    companion object {
        val DEFAULT = UserPreferences(
            themeMode = ThemeMode.SYSTEM,
            selectedBookTopic = "Computer Science"
        )
    }
}
