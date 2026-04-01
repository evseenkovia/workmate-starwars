package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.VehicleUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class VehicleRepositoryImpl(
    private val apiService: SwapiApiService
) : VehicleRepository {

    private val _cache = MutableStateFlow<Map<Int, VehicleUiModel>>(emptyMap())
    val cache = _cache.asStateFlow()

    override fun getVehicleFromCache(id: Int): VehicleUiModel? = _cache.value[id]

    override suspend fun getVehicleById(id: Int): Result<VehicleUiModel> = withContext(Dispatchers.IO) {
        // Проверяем кэш
        _cache.value[id]?.let { return@withContext Result.success(it) }

        try {
            val response = apiService.getVehicleById(id)

            if (response.isSuccessful && response.body() != null) {
                val vehicle = response.body()!!.toUiModel()
                _cache.update { current -> current + (vehicle.id to vehicle) }
                Result.success(vehicle)
            } else {
                Result.failure(Exception("Транспорт с id $id не найден"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVehiclesByIds(ids: List<Int>): List<VehicleUiModel> = withContext(Dispatchers.IO) {
        coroutineScope {
            ids.map { id ->
                async {
                    getVehicleById(id).getOrNull()
                }
            }.mapNotNull { it.await() }
        }
    }
}
