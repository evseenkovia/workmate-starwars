package com.example.workmate_starwars.data.remote

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SwapiApi {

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
}
