package com.example.workmate_starwars.ui.details

import com.example.workmate_starwars.ui.CharacterUiModel

data class CharacterDetailState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val character: CharacterUiModel? = null
)
