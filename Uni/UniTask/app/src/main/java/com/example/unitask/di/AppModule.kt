package com.example.unitask.di

import com.example.unitask.data.analytics.FirebaseAnalyticsTracker
import com.example.unitask.data.local.LocationHelper
import com.example.unitask.data.local.UserPreferencesRepositoryImpl
import com.example.unitask.data.repository.AuthRepositoryImpl
import com.example.unitask.data.repository.BookRepositoryImpl
import com.example.unitask.data.repository.TaskRepositoryImpl
import com.example.unitask.domain.analytics.AnalyticsTracker
import com.example.unitask.domain.location.LocationProvider
import com.example.unitask.domain.repository.AuthRepository
import com.example.unitask.domain.repository.BookRepository
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.domain.repository.UserPreferencesRepository
import com.example.unitask.domain.usecase.AddClassUseCase
import com.example.unitask.domain.usecase.AddTaskUseCase
import com.example.unitask.domain.usecase.DeleteClassUseCase
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetClassesUseCase
import com.example.unitask.domain.usecase.GetCurrentUserUseCase
import com.example.unitask.domain.usecase.GetNearbyLibrariesUseCase
import com.example.unitask.domain.usecase.GetRecommendedBooksUseCase
import com.example.unitask.domain.usecase.GetTaskByIdUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ObserveCurrentUserUseCase
import com.example.unitask.domain.usecase.ObserveUserPreferencesUseCase
import com.example.unitask.domain.usecase.RefreshBooksUseCase
import com.example.unitask.domain.usecase.SetSelectedBookTopicUseCase
import com.example.unitask.domain.usecase.SetThemeModeUseCase
import com.example.unitask.domain.usecase.SignInUseCase
import com.example.unitask.domain.usecase.SignOutUseCase
import com.example.unitask.domain.usecase.SignUpUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.domain.usecase.UpdateTaskUseCase
import com.example.unitask.domain.usecase.ValidateAuthInputUseCase
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.presentation.viewmodel.ClassesViewModel
import com.example.unitask.presentation.viewmodel.DashboardViewModel
import com.example.unitask.presentation.viewmodel.ScheduleViewModel
import com.example.unitask.presentation.viewmodel.SessionViewModel
import com.example.unitask.presentation.viewmodel.SettingsViewModel
import com.example.unitask.presentation.viewmodel.TaskDetailViewModel
import com.example.unitask.presentation.viewmodel.TasksViewModel
import com.example.unitask.presentation.viewmodel.ThemeViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<AuthRepository> {
        AuthRepositoryImpl(
            auth = get(),
            firestore = get(),
            messaging = get()
        )
    }

    single<AnalyticsTracker> { FirebaseAnalyticsTracker(analytics = get()) }

    single<LocationProvider> { LocationHelper(androidContext()) }

    single<BookRepository> { BookRepositoryImpl(openLibraryApi = get(), bookDao = get()) }

    single<UserPreferencesRepository> { UserPreferencesRepositoryImpl(dataStore = get()) }

    single<TaskRepository> {
        TaskRepositoryImpl(
            firestore = get(),
            auth = get(),
            analytics = get(),
            libraryApi = get()
        )
    }

    factoryOf(::GetTasksUseCase)
    factoryOf(::AddTaskUseCase)
    factoryOf(::GetTaskByIdUseCase)
    factoryOf(::UpdateTaskUseCase)
    factoryOf(::ToggleTaskUseCase)
    factoryOf(::DeleteTaskUseCase)

    factoryOf(::GetClassesUseCase)
    factoryOf(::AddClassUseCase)
    factoryOf(::DeleteClassUseCase)

    factoryOf(::GetRecommendedBooksUseCase)
    factoryOf(::RefreshBooksUseCase)
    factoryOf(::GetNearbyLibrariesUseCase)

    factoryOf(::SignInUseCase)
    factoryOf(::SignUpUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::ObserveCurrentUserUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::ValidateAuthInputUseCase)

    factoryOf(::ObserveUserPreferencesUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::SetSelectedBookTopicUseCase)

    viewModelOf(::ThemeViewModel)
    viewModelOf(::SessionViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::TasksViewModel)
    viewModelOf(::ScheduleViewModel)
    viewModelOf(::ClassesViewModel)
    viewModelOf(::TaskDetailViewModel)
    viewModelOf(::SettingsViewModel)
}
