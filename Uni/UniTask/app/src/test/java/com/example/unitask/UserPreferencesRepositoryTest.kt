package com.example.unitask

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.unitask.data.local.UserPreferencesRepositoryImpl
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class UserPreferencesRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun defaultsAreUsedWhenNothingIsSaved() = runTest {
        withRepository { assertEquals(UserPreferences.DEFAULT, it.preferences.first()) }
    }

    // One write per file: on a Windows JVM DataStore cannot replace an existing file.
    @Test
    fun themeSurvivesRestart() = runTest {
        withRepository { it.setThemeMode(ThemeMode.DARK) }

        withRepository { assertEquals(ThemeMode.DARK, it.preferences.first().themeMode) }
    }

    @Test
    fun bookTopicSurvivesRestart() = runTest {
        withRepository { it.setSelectedBookTopic("History") }

        withRepository { assertEquals("History", it.preferences.first().selectedBookTopic) }
    }

    /** Opens the store on the same file and fully closes it afterwards, like an app process does. */
    private suspend fun withRepository(block: suspend (UserPreferencesRepositoryImpl) -> Unit) {
        val job = Job()
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + job)
        ) { File(folder.root, "test.preferences_pb") }
        try {
            block(UserPreferencesRepositoryImpl(dataStore))
        } finally {
            job.cancelAndJoin()
        }
    }
}
