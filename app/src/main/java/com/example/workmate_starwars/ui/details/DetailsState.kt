package com.example.workmate_starwars.ui.details

import com.example.workmate_starwars.ui.model.CharacterUiModel

data class DetailsState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val character: CharacterUiModel? = null
)
