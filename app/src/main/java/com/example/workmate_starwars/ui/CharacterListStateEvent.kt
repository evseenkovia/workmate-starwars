package com.example.workmate_starwars.ui

data class CharacterListState(
    val characters: List<SWCharacterUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)