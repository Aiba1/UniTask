package com.example.unitask

import android.app.Application
import com.example.unitask.di.appModule
import com.example.unitask.di.databaseModule
import com.example.unitask.di.firebaseModule
import com.example.unitask.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class UniTaskApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@UniTaskApplication)
            modules(firebaseModule, networkModule, databaseModule, appModule)
        }
    }
}
