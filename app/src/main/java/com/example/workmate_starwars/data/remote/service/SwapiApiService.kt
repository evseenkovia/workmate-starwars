package com.example.workmate_starwars.data.remote.service

import com.example.workmate_starwars.data.remote.responses.CharacterListResponse
import com.example.workmate_starwars.data.remote.responses.CharacterResponse
import com.example.workmate_starwars.data.remote.responses.FilmResponse
import com.example.workmate_starwars.data.remote.responses.PlanetResponse
import com.example.workmate_starwars.data.remote.responses.SpeciesResponse
import com.example.workmate_starwars.data.remote.responses.StarshipResponse
import com.example.workmate_starwars.data.remote.responses.VehicleResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SwapiApiService {

    // Получить всех персонажей (постранично)
    @GET("people/")
    suspend fun getCharacters(
        @Query("page") page: Int = 1
    ): Response<CharacterListResponse>

    // Поиск персонажа по имени
    @GET("people/")
    suspend fun searchCharacters(
        @Query("search") query: String?
    ): Response<CharacterListResponse>

    // Детальная информация по конкретному ID
    @GET("people/{id}/")
    suspend fun getCharacterById(
        @Path("id") id: Int
    ): Response<CharacterResponse>

    @GET("planets/{id}")
    suspend fun getPlanetById(@Path("id") id: Int): Response<PlanetResponse>

    @GET("films/{id}")
    suspend fun getFilmById(@Path("id") id: Int): Response<FilmResponse>

    @GET("starships/{id}")
    suspend fun getStarshipById(@Path("id") id: Int): Response<StarshipResponse>

    @GET("vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: Int): Response<VehicleResponse>

    @GET("species/{id}")
    suspend fun getSpeciesById(@Path("id") id: Int): Response<SpeciesResponse>
}