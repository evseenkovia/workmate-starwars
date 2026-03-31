package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.SwapiApi
import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.ui.CharacterUiModel
import kotlin.toString

class CharacterRepositoryImpl(
    val apiService: SwapiApi
) : CharacterRepository {
//    override suspend fun getAll(): Result<List<CharacterUiModel>> {
//        apiService.
//    }

    override suspend fun getById(id: Int): Result<CharacterUiModel> {
        val response = apiService.getCharacterById(id)

        if (response.isSuccessful) {
            return Result.success(response.body()!!.toUiModel())
        } else {
            val errorMsg = response.body()?.toString() ?: "Персонаж с id = $id не найден"
            return Result.failure(Exception(errorMsg))
        }
    }
}