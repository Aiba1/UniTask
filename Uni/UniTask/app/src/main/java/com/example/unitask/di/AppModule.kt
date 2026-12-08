package com.example.unitask.di

import com.example.unitask.data.repository.AuthRepositoryImpl
import com.example.unitask.data.repository.TaskRepositoryImpl
import com.example.unitask.domain.repository.AuthRepository
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.presentation.viewmodel.MainViewModel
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

    viewModelOf(::AuthViewModel)
    viewModelOf(::MainViewModel)
}
