package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.SwapiApi
import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.ui.CharacterUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class CharacterRepositoryImpl(
    private val apiService: SwapiApi
) : CharacterRepository {

    // Приватный кэш
    private val _cache = MutableStateFlow<Map<Int, CharacterUiModel>>(emptyMap())

    // Экспортируем readonly (для доступа к деталям)
    val cache: StateFlow<Map<Int, CharacterUiModel>> = _cache.asStateFlow()

    override fun getCharacterFromCache(id: Int): CharacterUiModel? = _cache.value[id]

    override suspend fun getById(id: Int): Result<CharacterUiModel> = withContext(Dispatchers.IO) {
        _cache.value[id]?.let { return@withContext Result.success(it) }

        val response = apiService.getCharacterById(id)

        if (response.isSuccessful) {
            val newCharacter = response.body()!!.toUiModel()
            updateCache(newCharacter)
            Result.success(newCharacter)
        } else {
            Result.failure(Exception("Персонаж с id = $id не найден"))
        }
    }

    override suspend fun search(query: String?): Result<List<CharacterUiModel>> =
        withContext(Dispatchers.IO) {
            val response = apiService.searchCharacters(query)
            if (response.isSuccessful) {
                val newModels = response.body()?.results?.map { it.toUiModel() } ?: emptyList()

                // Обновляем кэш
                newModels.forEach { updateCache(it) }

                Result.success(newModels)
            } else {
                Result.failure(Exception("По запросу \"$query\" ничего не найдено"))
            }
        }

    override suspend fun getPage(page: Int): Result<List<CharacterUiModel>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCharacters(page)
            if (response.isSuccessful) {
                val newModels = response.body()?.results?.map { it.toUiModel() } ?: emptyList()
                newModels.forEach { updateCache(it) }
                Result.success(newModels)
            } else {
                Result.failure(Exception("Ошибка сервера"))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    private fun updateCache(character: CharacterUiModel) {
        _cache.update { current ->
            current.toMutableMap().apply {
                put(character.id, character)
            }
        }
    }
}