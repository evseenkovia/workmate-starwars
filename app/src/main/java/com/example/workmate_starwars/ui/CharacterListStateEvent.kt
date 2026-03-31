package com.example.workmate_starwars.ui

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