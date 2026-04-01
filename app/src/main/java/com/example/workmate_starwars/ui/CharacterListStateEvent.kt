package com.example.workmate_starwars.ui

import com.example.workmate_starwars.ui.model.CharacterUiModel

data class CharacterListState(
    val characters: List<CharacterUiModel> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

sealed interface CharacterListIntent {
    data class SearchByQuery(val query: String) : CharacterListIntent
    object Retry
}