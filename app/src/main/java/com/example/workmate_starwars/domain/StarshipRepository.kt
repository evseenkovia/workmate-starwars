package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.StarshipUiModel

interface StarshipRepository {
    suspend fun getStarshipById(id: Int): Result<StarshipUiModel>
    fun getStarshipFromCache(id: Int): StarshipUiModel?
    suspend fun getStarshipsByIds(ids: List<Int>): List<StarshipUiModel>
}
