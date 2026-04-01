package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.PlanetUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class PlanetRepositoryImpl(
    private val apiService: SwapiApiService
) : PlanetRepository {

    private val _cache = MutableStateFlow<Map<Int, PlanetUiModel>>(emptyMap())
    val cache = _cache.asStateFlow()

    override fun getPlanetFromCache(id: Int): PlanetUiModel? = _cache.value[id]

    override suspend fun getPlanetById(id: Int): Result<PlanetUiModel> = withContext(Dispatchers.IO) {
        // Проверяем кэш
        _cache.value[id]?.let { return@withContext Result.success(it) }

        try {
            val response = apiService.getPlanetById(id)

            if (response.isSuccessful && response.body() != null) {
                val planet = response.body()!!.toUiModel()
                _cache.update { current -> current + (planet.id to planet) }
                Result.success(planet)
            } else {
                Result.failure(Exception("Планета с id $id не найдена"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPlanetsByIds(ids: List<Int>): List<PlanetUiModel> = withContext(Dispatchers.IO) {
        coroutineScope {
            ids.map { id ->
                async {
                    getPlanetById(id).getOrNull()
                }
            }.mapNotNull { it.await() }
        }
    }
}