package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.CharacterUiModel

interface CharacterRepository {
    suspend fun getById(id : Int) : Result<CharacterUiModel>

    suspend fun search(query: String?) : Result<List<CharacterUiModel>>
    suspend fun getPage(page: Int): Result<List<CharacterUiModel>>
}
