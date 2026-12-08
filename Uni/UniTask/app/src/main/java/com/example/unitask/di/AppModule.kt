package com.example.unitask.di

import com.example.unitask.data.repository.AuthRepositoryImpl
import com.example.unitask.data.repository.TaskRepositoryImpl
import com.example.unitask.domain.repository.AuthRepository
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.domain.usecase.AddClassUseCase
import com.example.unitask.domain.usecase.AddTaskUseCase
import com.example.unitask.domain.usecase.DeleteClassUseCase
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetClassesUseCase
import com.example.unitask.domain.usecase.GetNearbyLibrariesUseCase
import com.example.unitask.domain.usecase.GetRecommendedBooksUseCase
import com.example.unitask.domain.usecase.GetTaskByIdUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.SignInUseCase
import com.example.unitask.domain.usecase.SignOutUseCase
import com.example.unitask.domain.usecase.SignUpUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.domain.usecase.UpdateTaskUseCase
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.presentation.viewmodel.MainViewModel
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

    single<TaskRepository> {
        TaskRepositoryImpl(
            firestore = get(),
            auth = get(),
            analytics = get(),
            openLibraryApi = get(),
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
    factoryOf(::GetNearbyLibrariesUseCase)

    factoryOf(::SignInUseCase)
    factoryOf(::SignUpUseCase)
    factoryOf(::SignOutUseCase)

    viewModelOf(::AuthViewModel)
    viewModelOf(::MainViewModel)
}
