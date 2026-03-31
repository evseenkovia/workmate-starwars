package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.CharacterUiModel

interface CharacterRepository {
//    suspend fun getAll() : Result<List<CharacterUiModel>>
    suspend fun getById(id : Int) : Result<CharacterUiModel>
}