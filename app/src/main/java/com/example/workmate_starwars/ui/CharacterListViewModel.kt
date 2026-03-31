package com.example.workmate_starwars.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_starwars.domain.CharacterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterListViewModel(
    val characterRepository: CharacterRepository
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
        _state.update {
            it.copy(
                characters = emptyList(),
                searchQuery = "",
                isLoading = true,
                error = null
            )
        }

        var loadedCharacters = mutableListOf<CharacterUiModel>()

        viewModelScope.launch {
            for (id in 1..5) {
                val result = characterRepository.getById(id)

                result.onSuccess { character ->
                    loadedCharacters.add(character)
                }
                _state.update {
                    it.copy(
                        characters = loadedCharacters.toList(),
                        isLoading = false,
                        error = null
                    )
                }
            }

            _state.update {
                it.copy(
                    isLoading = false,
                    error = null
                )
            }
        }


    }

    // Текстовый поиск персонажей
    private fun searchByQuery(query: String) {}

}