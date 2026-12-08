package com.example.unitask

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.unitask.data.local.AppDatabase
import com.example.unitask.data.remote.api.OpenLibraryApi
import com.example.unitask.data.remote.dto.BookDto
import com.example.unitask.data.remote.dto.BookSearchResponseDto
import com.example.unitask.data.repository.BookRepositoryImpl
import com.example.unitask.domain.repository.NetworkResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class BookRepositoryTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private var database = openDatabase()

    @After
    fun tearDown() {
        database.close()
        context.deleteDatabase(DB_NAME)
    }

    @Test
    fun cachedBooksSurviveReopeningDatabaseWithoutNetwork() = runTest {
        val online = repository { books("/b", "/a") }
        assertEquals(NetworkResult.Success(2), online.refreshBooks(TOPIC))

        database.close()
        database = openDatabase()
        val offline = repository { throw IOException() }

        assertTrue(offline.refreshBooks(TOPIC) is NetworkResult.Error)
        val cached = offline.observeBooks(TOPIC).first()
        assertEquals(listOf("/b", "/a"), cached.map { it.key })
        assertEquals(listOf("Ann", "Bob"), cached.first().authorNames)
    }

    @Test
    fun refreshReplacesOnlyItsOwnTopic() = runTest {
        repository { books("/old") }.run {
            refreshBooks(TOPIC)
            refreshBooks("Physics")
        }

        val repository = repository { books("/new") }
        repository.refreshBooks(TOPIC)

        assertEquals(listOf("/new"), repository.observeBooks(TOPIC).first().map { it.key })
        assertEquals(listOf("/old"), repository.observeBooks("Physics").first().map { it.key })
    }

    private fun openDatabase(): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME).build()

    private fun repository(response: () -> BookSearchResponseDto) = BookRepositoryImpl(
        openLibraryApi = object : OpenLibraryApi {
            override suspend fun searchBooks(query: String, limit: Int) = response()
        },
        bookDao = database.bookDao()
    )

    private fun books(vararg keys: String) = BookSearchResponseDto(
        numFound = keys.size,
        docs = keys.map { BookDto(it, "Title $it", listOf("Ann", "Bob"), 2001) }
    )

    private companion object {
        const val DB_NAME = "book-repository-test.db"
        const val TOPIC = "Computer Science"
    }
}
