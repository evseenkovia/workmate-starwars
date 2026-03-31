package com.example.workmate_starwars.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CharacterListViewModel(
    // repository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState())
    val state = _state.asStateFlow()

    // Обрабатываем действия пользователя
    fun reducer(intent: CharacterListIntent) {
        when (intent) {
            is CharacterListIntent.SearchByQuery -> {}
            CharacterListIntent.Retry -> {}
        }
    }

    init {
        loadCharacters()
    }

    // Загрузка персонажей с API
    private fun loadCharacters() {

    }

    // Текстовый поиск персонажей
    private fun searchByQuery(query: String) {}

}