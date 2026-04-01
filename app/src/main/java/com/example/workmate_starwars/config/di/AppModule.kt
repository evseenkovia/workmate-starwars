package com.example.workmate_starwars.config.di

import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.domain.CharacterRepository
import com.example.workmate_starwars.domain.CharacterRepositoryImpl
import com.example.workmate_starwars.domain.FilmRepository
import com.example.workmate_starwars.domain.FilmRepositoryImpl
import com.example.workmate_starwars.domain.PlanetRepository
import com.example.workmate_starwars.domain.PlanetRepositoryImpl
import com.example.workmate_starwars.domain.SpeciesRepository
import com.example.workmate_starwars.domain.SpeciesRepositoryImpl
import com.example.workmate_starwars.domain.StarshipRepository
import com.example.workmate_starwars.domain.StarshipRepositoryImpl
import com.example.workmate_starwars.domain.VehicleRepository
import com.example.workmate_starwars.domain.VehicleRepositoryImpl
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
        .connectionPool(ConnectionPool(0, 1, TimeUnit.NANOSECONDS))
        .protocols(listOf(Protocol.HTTP_1_1))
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
    single<SwapiApiService> {
        get<Retrofit>().create(SwapiApiService::class.java)
    }

    // Repositories
    single<PlanetRepository> { PlanetRepositoryImpl(get()) }
    single<FilmRepository> { FilmRepositoryImpl(get()) }
    single<SpeciesRepository> { SpeciesRepositoryImpl(get()) }
    single<VehicleRepository> { VehicleRepositoryImpl(get()) }
    single<StarshipRepository> { StarshipRepositoryImpl(get()) }
    single<CharacterRepository> {
        CharacterRepositoryImpl(
            apiService = get(),
            planetRepository = get(),
            filmRepository = get(),
            speciesRepository = get(),
            vehicleRepository = get(),
            starshipRepository = get()
        )
    }

    // ViewModels
    viewModel { CharacterListViewModel(get()) }
    viewModel { DetailsViewModel(get()) }
}
