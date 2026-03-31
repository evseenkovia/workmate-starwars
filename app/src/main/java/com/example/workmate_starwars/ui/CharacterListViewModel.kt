package com.example.workmate_starwars.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_starwars.domain.CharacterRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterListViewModel(
    val characterRepository: CharacterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState())
    val state = _state.asStateFlow()

    private val latency = 500L

    private val searchQueryFlow = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    // Обрабатываем действия пользователя
    fun reducer(intent: CharacterListIntent) {
        when (intent) {
            is CharacterListIntent.SearchByQuery -> {
                _state.update { it.copy(searchQuery = intent.query) }
                searchQueryFlow.tryEmit(intent.query)
            }

            CharacterListIntent.Retry -> {}
        }
    }

    init {
        loadAllCharacters()
        setupSearchDebounce()
    }

    private fun loadAllCharacters(){
        viewModelScope.launch {
            performLoadCharacters()
        }
    }

    // Загрузка персонажей с API
    private suspend fun performLoadCharacters() {
        _state.update { it.copy(isLoading = true, characters = emptyList()) }

        // Запускаем 5 запросов одновременно
        val deferreds = (1..5).map { id ->
            viewModelScope.async { characterRepository.getById(id) }
        }

        // Собираем результаты по мере готовности
        deferreds.awaitAll().forEach { result ->
            result.onSuccess { character ->
                _state.update { s -> s.copy(characters = (s.characters + character).distinctBy { it.id }) }
            }
        }

        _state.update { it.copy(isLoading = false) }
    }


    @OptIn(FlowPreview::class)
    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(latency)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        performLoadCharacters()
                    } else {
                        searchByQuery(query)
                    }
                }
        }
    }

    // Текстовый поиск персонажей
    private suspend fun searchByQuery(query: String?) {
        _state.update { it.copy(isLoading = true, error = null) }

        val searchResult = characterRepository.search(query)
        searchResult
            .onSuccess { characters ->
                _state.update {
                    it.copy(
                        characters = characters,
                        isLoading = false
                    )
                }
            }
            .onFailure { exception ->
                _state.update {
                    it.copy(
                        error = exception.message,
                        characters = emptyList(),
                        isLoading = false
                    )
                }
            }
    }
}
