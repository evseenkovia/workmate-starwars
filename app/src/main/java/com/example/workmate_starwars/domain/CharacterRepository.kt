package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.CharacterUiModel
import kotlinx.coroutines.flow.StateFlow

interface CharacterRepository {
    suspend fun getById(id : Int) : Result<CharacterUiModel>

    suspend fun search(query: String?) : Result<List<CharacterUiModel>>
    suspend fun getPage(page: Int): Result<List<CharacterUiModel>>
    fun getCharacterFromCache(id: Int): CharacterUiModel?

    suspend fun getEnrichedCharacter(id: Int): Result<CharacterUiModel>
}
