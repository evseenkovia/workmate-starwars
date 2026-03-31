package com.example.workmate_starwars.config.di

import com.example.workmate_starwars.data.remote.SwapiApi
import com.example.workmate_starwars.domain.CharacterRepository
import com.example.workmate_starwars.domain.CharacterRepositoryImpl
import com.example.workmate_starwars.ui.CharacterListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {
    val BASE_URL = "https://swapi.dev/api/"

    // Retrofit
    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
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
}