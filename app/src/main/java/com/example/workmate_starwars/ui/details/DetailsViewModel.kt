package com.example.workmate_starwars.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_starwars.domain.CharacterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val characterRepository: CharacterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterDetailState())
    val state: StateFlow<CharacterDetailState> = _state.asStateFlow()

    fun loadCharacter(characterId: Int) {
        // Сначала проверяем в кэше
        val cachedCharacter = characterRepository.getCharacterFromCache(characterId)

        if (cachedCharacter != null && _state.value.character?.id != characterId) {
            // Если есть в кэше и это не тот же персонаж - отображаем
            _state.update {
                it.copy(
                    character = cachedCharacter,
                    isLoading = false,
                    error = null
                )
            }
        }

        // Всегда загружаем актуальные данные из сети
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = characterRepository.getById(characterId)

            result.onSuccess { character ->
                _state.update {
                    it.copy(
                        character = character,
                        isLoading = false,
                        error = null
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Ошибка загрузки персонажа"
                    )
                }
            }
        }
    }
}
