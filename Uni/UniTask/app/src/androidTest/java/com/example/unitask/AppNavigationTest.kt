package com.example.unitask

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.assertTouchWidthIsEqualTo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.unitask.domain.analytics.AnalyticsTracker
import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.model.UserPreferences
import com.example.unitask.domain.repository.AuthRepository
import com.example.unitask.domain.repository.BookRepository
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

/** Drives the real navigation graph with in-memory repositories, so no Firebase account is needed. */
@RunWith(AndroidJUnit4::class)
class AppNavigationTest {

    private val authRepository = FakeAuthRepository()
    private val taskRepository = FakeTaskRepository()
    private val bookRepository = OfflineBookRepository()
    private val preferencesRepository = FakeUserPreferencesRepository()

    init {
        // Runs before the rule launches MainActivity.
        loadKoinModules(
            module {
                single<AuthRepository> { authRepository }
                single<TaskRepository> { taskRepository }
                single<BookRepository> { bookRepository }
                single<UserPreferencesRepository> { preferencesRepository }
                single<AnalyticsTracker> { NoOpAnalyticsTracker }
            }
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val instrumentation = InstrumentationRegistry.getInstrumentation()
            instrumentation.uiAutomation.grantRuntimePermission(
                instrumentation.targetContext.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun invalidLoginShowsErrorsUnderFields() {
        rule.onNode(hasText("Sign In") and isButton()).performClick()

        rule.onNodeWithText("Please enter an email").assertIsDisplayed()
        rule.onNodeWithText("Password must be at least 6 characters").assertIsDisplayed()
    }

    @Test
    fun tabsReturnToHomeAfterFreshLogin() {
        signIn()

        openTab("Tasks")
        assertOnTasks()
        openTab("Classes")
        rule.onNodeWithText("No classes added yet.").assertIsDisplayed()
        openTab("Home")
        assertOnHome()
        openTab("Tasks")
        assertOnTasks()
        openTab("Schedule")
        rule.onNodeWithText("No classes on Monday.").assertIsDisplayed()

        pressBack()
        rule.waitForIdle()
        assertOnHome()
    }

    @Test
    fun editingTaskUpdatesListAndSurvivesRecreation() {
        signIn()
        openTab("Tasks")
        rule.onNodeWithText(TASK_TITLE).performClick()
        rule.onNodeWithText("Task details").assertIsDisplayed()

        rule.onNode(hasSetTextAction() and hasText(TASK_TITLE)).performTextReplacement("")
        rule.onNodeWithText("Save changes").performClick()
        rule.onNodeWithText("Title cannot be empty").assertIsDisplayed()

        rule.onNode(hasSetTextAction() and hasText("Task title")).performTextReplacement("Edited")
        rule.activityRule.scenario.recreate()
        rule.onNodeWithText("Task details").assertIsDisplayed()
        rule.onNodeWithText("Save changes").performClick()

        rule.waitForIdle()
        assertOnTasks()
        rule.onNodeWithText("Edited").assertIsDisplayed()
        assertEquals("Edited", taskRepository.tasks.value.single().title)
    }

    @Test
    fun deletingTaskFromDetailsReturnsToList() {
        signIn()
        openTab("Tasks")
        rule.onNodeWithText(TASK_TITLE).performClick()
        rule.onNodeWithContentDescription("Delete task").performClick()

        rule.waitForIdle()
        assertOnTasks()
        rule.onNodeWithText("Task deleted").assertIsDisplayed()
        rule.onNodeWithText("Nothing here yet", substring = true).assertIsDisplayed()
        assertTrue(taskRepository.tasks.value.isEmpty())
    }

    @Test
    fun taskCheckboxIsLargeEnoughAndTogglesTask() {
        signIn()
        openTab("Tasks")

        rule.onNodeWithContentDescription("Mark as completed")
            .assertTouchHeightIsEqualTo(48.dp)
            .assertTouchWidthIsEqualTo(48.dp)
            .performClick()
            .assertIsOn()
        assertTrue(taskRepository.tasks.value.single().isCompleted)
    }

    @Test
    fun addTaskDialogValidatesTitleAndOpensTimePickerFromField() {
        signIn()
        openTab("Tasks")
        rule.onNodeWithContentDescription("Add task").performClick()

        rule.onNodeWithText("Add").performClick()
        rule.onNodeWithText("Title cannot be empty").assertIsDisplayed()

        rule.onNode(hasSetTextAction() and hasText("Task title")).performTextReplacement("Essay")
        rule.onNodeWithText("Title cannot be empty").assertDoesNotExist()

        rule.onNodeWithText("Time / deadline").performClick()
        rule.onNodeWithText("Select time").assertIsDisplayed()
    }

    @Test
    fun addClassDialogKeepsInputAndFitsInLandscape() {
        signIn()
        openTab("Schedule")
        rule.onNodeWithText("Tuesday").performClick()
        rule.onNodeWithContentDescription("Add class").performClick()
        rule.onNode(hasSetTextAction() and hasText("Subject")).performTextReplacement("Physics")

        rule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        rule.waitUntil(10_000) {
            rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }

        rule.onNodeWithText("Physics").assertExists()
        rule.onNodeWithText("Add").assertIsDisplayed()
        rule.onNodeWithText("Day").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Select end time").performScrollTo().performClick()
        rule.onNodeWithText("OK").assertIsDisplayed().performClick()
        rule.onNodeWithText("Cancel").performClick()

        rule.onNodeWithText("No classes on Tuesday.").assertIsDisplayed()
    }

    @Test
    fun retryReloadsTasksAfterError() {
        taskRepository.isFailing = true
        signIn()
        openTab("Tasks")
        rule.onNodeWithText("do not have access", substring = true).assertIsDisplayed()

        taskRepository.isFailing = false
        rule.onNodeWithText("Retry").performClick()

        rule.onNodeWithText(TASK_TITLE).assertIsDisplayed()
    }

    @Test
    fun signOutReturnsToLoginAndNextLoginStartsAtHome() {
        signIn()
        openTab("Tasks")
        openTab("Schedule")
        openTab("Home")

        rule.onNodeWithContentDescription("Profile").performClick()
        rule.onNodeWithText("Sign out").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Your personal study organizer").assertIsDisplayed()

        signIn()
        assertOnHome()
        openTab("Tasks")
        assertOnTasks()
    }

    @Test
    fun failedRefreshKeepsCachedBooksVisible() {
        signIn()

        rule.onNodeWithText("Showing offline data", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Cached book").assertExists()

        // Nothing is cached for this topic, so the blocking error is shown instead.
        rule.onNodeWithText("Mathematics").performClick()
        rule.onNodeWithText("No internet connection", substring = true).assertExists()
        assertEquals("Mathematics", preferencesRepository.preferences.value.selectedBookTopic)
        rule.onNodeWithText("Showing offline data", substring = true).assertDoesNotExist()
    }

    @Test
    fun themeIsChangedFromSettings() {
        signIn()
        rule.onNodeWithContentDescription("Profile").performClick()
        rule.onNodeWithText("Settings").performClick()
        rule.onNodeWithText("Dark").performClick().assertIsSelected()
        assertEquals(ThemeMode.DARK, preferencesRepository.preferences.value.themeMode)

        rule.onNodeWithContentDescription("Back").performClick()
        rule.waitForIdle()
        assertOnHome()
    }

    private fun isButton() = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    private fun signIn() {
        authRepository.currentUser.value = AuthUser("uid", "alex@example.com", "Alex")
        rule.waitForIdle()
    }

    /** The label may also be a screen title; the bottom bar icon carries it as a description. */
    private fun openTab(label: String) {
        rule.onNodeWithContentDescription(label, useUnmergedTree = true).performClick()
        rule.waitForIdle()
    }

    private fun assertOnHome() {
        rule.onNodeWithText("Today’s tasks").assertExists()
    }

    private fun assertOnTasks() {
        rule.onNodeWithContentDescription("Add task").assertIsDisplayed()
        assertEquals(0, rule.onAllNodesWithText("Today’s tasks").fetchSemanticsNodes().size)
    }

    private companion object {
        const val TASK_TITLE = "Read chapter 1"
    }

    private class FakeAuthRepository : AuthRepository {
        override val currentUser = MutableStateFlow<AuthUser?>(null)
        override fun getCurrentUser(): AuthUser? = currentUser.value
        override suspend fun signIn(email: String, password: String) = Unit
        override suspend fun signUp(email: String, password: String, displayName: String) = Unit
        override suspend fun saveFcmToken() = Unit
        override fun signOut() {
            currentUser.value = null
        }
    }

    private object NoOpAnalyticsTracker : AnalyticsTracker {
        override fun logScreen(screenName: String) = Unit
        override fun logEvent(name: String, params: Map<String, String>) = Unit
    }

    private class OfflineBookRepository : BookRepository {
        override fun observeBooks(topic: String): Flow<List<BookDoc>> = flowOf(
            if (topic == "Computer Science") listOf(BookDoc("/1", "Cached book", null, null)) else emptyList()
        )
        override suspend fun refreshBooks(topic: String) = NetworkResult.Error(AppError.NO_NETWORK)
    }

    private class FakeUserPreferencesRepository : UserPreferencesRepository {
        override val preferences = MutableStateFlow(UserPreferences.DEFAULT)
        override suspend fun setThemeMode(themeMode: ThemeMode) {
            preferences.update { it.copy(themeMode = themeMode) }
        }
        override suspend fun setSelectedBookTopic(topic: String) {
            preferences.update { it.copy(selectedBookTopic = topic) }
        }
    }

    private class FakeTaskRepository : TaskRepository {
        val tasks = MutableStateFlow(listOf(TaskItem("task1", TASK_TITLE, "12:00", false)))

        var isFailing = false

        override fun getTasksFlow(): Flow<List<TaskItem>> = flow {
            if (isFailing) throw AppException(AppError.PERMISSION_DENIED)
            emitAll(tasks)
        }
        override fun getClassesFlow(): Flow<List<ClassItem>> = flowOf(emptyList())
        override suspend fun getTaskById(taskId: String) = tasks.value.find { it.id == taskId }
        override suspend fun addTask(title: String, time: String) = Unit
        override suspend fun updateTask(taskId: String, title: String, time: String) {
            tasks.update { list -> list.map { if (it.id == taskId) it.copy(title = title, time = time) else it } }
        }
        override suspend fun toggleTask(taskId: String, currentCompletedState: Boolean) {
            tasks.update { list ->
                list.map { if (it.id == taskId) it.copy(isCompleted = !currentCompletedState) else it }
            }
        }
        override suspend fun deleteTask(taskId: String) {
            tasks.update { list -> list.filterNot { it.id == taskId } }
        }
        override suspend fun addClass(title: String, time: String, room: String, day: String) = Unit
        override suspend fun deleteClass(classId: String) = Unit
        override suspend fun fetchNearbyLibraries(
            latitude: Double,
            longitude: Double
        ): NetworkResult<List<LibraryItem>> = NetworkResult.Success(emptyList())
    }
}
