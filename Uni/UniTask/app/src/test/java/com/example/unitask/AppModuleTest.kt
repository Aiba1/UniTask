package com.example.unitask

import androidx.datastore.core.DataStore
import androidx.lifecycle.SavedStateHandle
import com.example.unitask.data.local.BookDao
import com.example.unitask.data.remote.api.LibraryApi
import com.example.unitask.data.remote.api.OpenLibraryApi
import com.example.unitask.di.appModule
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class AppModuleTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun checkKoinModules() {
        // Types provided by firebaseModule, networkModule, databaseModule and the navigation back stack entry.
        appModule.verify(
            extraTypes = listOf(
                FirebaseAuth::class,
                FirebaseFirestore::class,
                FirebaseAnalytics::class,
                FirebaseMessaging::class,
                BookDao::class,
                DataStore::class,
                OpenLibraryApi::class,
                LibraryApi::class,
                SavedStateHandle::class
            )
        )
    }
}
