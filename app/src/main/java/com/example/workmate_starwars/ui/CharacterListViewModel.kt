package com.example.workmate_starwars.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workmate_starwars.domain.CharacterRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterListViewModel(
    private val characterRepository: CharacterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CharacterListState())
    val state: StateFlow<CharacterListState> = _state.asStateFlow()

    private val latency = 500L
    private val searchQueryFlow = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    init {
        setupSearchDebounce()
        loadInitialData()
    }

    fun reducer(intent: CharacterListIntent) {
        when (intent) {
            is CharacterListIntent.SearchByQuery -> {
                _state.update { it.copy(searchQuery = intent.query) }
                searchQueryFlow.tryEmit(intent.query)
            }
            CharacterListIntent.Retry -> {
                loadInitialData()
            }
        }
    }

    // Загрузка начальных данных
    private fun loadInitialData() {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, error = null, characters = emptyList())
            }

            // Загружаем первую страницу
            val result = characterRepository.getPage(1)

            result.onSuccess { characters ->
                _state.update {
                    it.copy(
                        characters = characters,
                        isLoading = false
                    )
                }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(latency)
                .distinctUntilChanged()
                .collectLatest { query ->
                    performSearch(query)
                }
        }
    }

    private suspend fun performSearch(query: String) {
        // Сохраняем текущих персонажи на случай, если поиск вернет ошибку
//        val previousCharacters = _state.value.characters

        _state.update {
            it.copy(isLoading = true, error = null)
        }

        if (query.isBlank()) {
            // Пустой запрос — показываем начальные данные
            loadInitialData()
            return
        }

        val result = characterRepository.search(query)

        result.onSuccess { searchResults ->
            if (searchResults.isNotEmpty()){
                _state.update {
                    it.copy(
                        characters = searchResults,
                        isLoading = false
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        error = "По запросу $query ничего не найдено",
                        isLoading = false
                    )
                }
            }
        }.onFailure { error ->
            _state.update {
                it.copy(
                    isLoading = false,
                    error = error.message,
                    characters = emptyList()
                )
            }
        }
    }
}
