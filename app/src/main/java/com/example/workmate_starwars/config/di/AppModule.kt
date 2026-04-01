package com.example.workmate_starwars.config.di

import com.example.workmate_starwars.data.remote.SwapiApi
import com.example.workmate_starwars.domain.CharacterRepository
import com.example.workmate_starwars.domain.CharacterRepositoryImpl
import com.example.workmate_starwars.ui.CharacterListViewModel
import com.example.workmate_starwars.ui.details.DetailsViewModel
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Protocol
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    val BASE_URL = "https://swapi.dev/api/"

    val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        // Добавьте это:
        .connectionPool(ConnectionPool(0, 1, TimeUnit.NANOSECONDS)) // Отключает пул (для теста)
        .protocols(listOf(Protocol.HTTP_1_1)) // Принудительно используем только HTTP 1.1 (решает проблемы с HTTP/2)
        .build()


    // Retrofit
    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    // Api Service
    single<SwapiApi> {
        get<Retrofit>().create(SwapiApi::class.java)
    }
    // Repository
    single<CharacterRepository> { CharacterRepositoryImpl(get()) }
    // ViewModel
    viewModel { CharacterListViewModel(get()) }
    viewModel { DetailsViewModel(get()) }
}
