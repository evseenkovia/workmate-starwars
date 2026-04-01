package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.SpeciesUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class SpeciesRepositoryImpl(
    private val apiService: SwapiApiService
) : SpeciesRepository {

    private val _cache = MutableStateFlow<Map<Int, SpeciesUiModel>>(emptyMap())
    val cache = _cache.asStateFlow()

    override fun getSpeciesFromCache(id: Int): SpeciesUiModel? = _cache.value[id]

    override suspend fun getSpeciesById(id: Int): Result<SpeciesUiModel> = withContext(Dispatchers.IO) {
        // Проверяем кэш
        _cache.value[id]?.let { return@withContext Result.success(it) }

        try {
            val response = apiService.getSpeciesById(id)

            if (response.isSuccessful && response.body() != null) {
                val species = response.body()!!.toUiModel()
                _cache.update { current -> current + (species.id to species) }
                Result.success(species)
            } else {
                Result.failure(Exception("Вид с id $id не найден"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSpeciesByIds(ids: List<Int>): List<SpeciesUiModel> = withContext(Dispatchers.IO) {
        coroutineScope {
            ids.map { id ->
                async {
                    getSpeciesById(id).getOrNull()
                }
            }.mapNotNull { it.await() }
        }
    }
}