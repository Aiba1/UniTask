package com.example.unitask.di

import com.example.unitask.data.remote.api.LibraryApi
import com.example.unitask.data.remote.api.OpenLibraryApi
import okhttp3.OkHttpClient
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val networkModule = module {
    single {
        // OpenLibrary and Overpass often need longer than the default 10 seconds.
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    single(named("openLibraryRetrofit")) {
        Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single(named("overpassRetrofit")) {
        Retrofit.Builder()
            .baseUrl("https://overpass-api.de/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single<OpenLibraryApi> {
        get<Retrofit>(named("openLibraryRetrofit")).create(OpenLibraryApi::class.java)
    }

    single<LibraryApi> {
        get<Retrofit>(named("overpassRetrofit")).create(LibraryApi::class.java)
    }
}
