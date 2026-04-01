package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.SpeciesUiModel

interface SpeciesRepository {
    suspend fun getSpeciesById(id: Int): Result<SpeciesUiModel>
    fun getSpeciesFromCache(id: Int): SpeciesUiModel?
    suspend fun getSpeciesByIds(ids: List<Int>): List<SpeciesUiModel>
}
