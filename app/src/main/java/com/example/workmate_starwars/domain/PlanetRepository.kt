package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.PlanetUiModel

interface PlanetRepository {
    suspend fun getPlanetById(id: Int): Result<PlanetUiModel>
    fun getPlanetFromCache(id: Int): PlanetUiModel?
    suspend fun getPlanetsByIds(ids: List<Int>): List<PlanetUiModel>
}