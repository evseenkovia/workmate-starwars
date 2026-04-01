package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.StarshipUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class StarshipRepositoryImpl(
    private val apiService: SwapiApiService
) : StarshipRepository {

    private val _cache = MutableStateFlow<Map<Int, StarshipUiModel>>(emptyMap())
    val cache = _cache.asStateFlow()

    override fun getStarshipFromCache(id: Int): StarshipUiModel? = _cache.value[id]

    override suspend fun getStarshipById(id: Int): Result<StarshipUiModel> = withContext(Dispatchers.IO) {
        // Проверяем кэш
        _cache.value[id]?.let { return@withContext Result.success(it) }

        try {
            val response = apiService.getStarshipById(id)

            if (response.isSuccessful && response.body() != null) {
                val starship = response.body()!!.toUiModel()
                _cache.update { current -> current + (starship.id to starship) }
                Result.success(starship)
            } else {
                Result.failure(Exception("Звездолет с id $id не найден"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getStarshipsByIds(ids: List<Int>): List<StarshipUiModel> = withContext(Dispatchers.IO) {
        coroutineScope {
            ids.map { id ->
                async {
                    getStarshipById(id).getOrNull()
                }
            }.mapNotNull { it.await() }
        }
    }
}