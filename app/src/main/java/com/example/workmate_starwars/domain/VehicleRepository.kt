package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.VehicleUiModel

interface VehicleRepository {
    suspend fun getVehicleById(id: Int): Result<VehicleUiModel>
    fun getVehicleFromCache(id: Int): VehicleUiModel?
    suspend fun getVehiclesByIds(ids: List<Int>): List<VehicleUiModel>
}
