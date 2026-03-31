package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.SwapiApi
import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.ui.CharacterUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class CharacterRepositoryImpl(
    val apiService: SwapiApi
) : CharacterRepository {

    // Поиск персонажа по id
    override suspend fun getById(id: Int): Result<CharacterUiModel> = withContext(Dispatchers.IO) {
        val response = apiService.getCharacterById(id)

        if (response.isSuccessful) {
            Result.success(response.body()!!.toUiModel())
        } else {
            val errorMsg = response.body()?.toString() ?: "Персонаж с id = $id не найден"
            Result.failure(Exception(errorMsg))
        }
    }

    // Поиск по запросу
    override suspend fun search(query: String?): Result<List<CharacterUiModel>> =
        withContext(Dispatchers.IO) {
            val response = apiService.searchCharacters(query)
            if (response.isSuccessful) {
                val uiModels = response.body()?.results?.map { it.toUiModel() }
                Result.success(uiModels ?: emptyList())
            } else {
                val errorMsg =
                    response.body()?.toString() ?: "По запросу \"$query\" ничего не найдено"
                Result.failure(Exception(errorMsg))
            }
        }

    override suspend fun getPage(page: Int): Result<List<CharacterUiModel>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCharacters(page) // GET people/?page=...
            if (response.isSuccessful) {
                val models = response.body()?.results?.map { it.toUiModel() } ?: emptyList()
                Result.success(models)
            } else {
                Result.failure(Exception("Ошибка сервера"))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }
}