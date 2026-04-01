package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toUiModel
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.FilmUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class FilmRepositoryImpl(
    private val apiService: SwapiApiService
) : FilmRepository {

    private val _cache = MutableStateFlow<Map<Int, FilmUiModel>>(emptyMap())
    val cache = _cache.asStateFlow()

    override fun getFilmFromCache(id: Int): FilmUiModel? = _cache.value[id]

    override suspend fun getFilmById(id: Int): Result<FilmUiModel> = withContext(Dispatchers.IO) {
        // Проверяем кэш
        _cache.value[id]?.let { return@withContext Result.success(it) }

        try {
            val response = apiService.getFilmById(id)

            if (response.isSuccessful && response.body() != null) {
                val film = response.body()!!.toUiModel()
                _cache.update { current -> current + (film.id to film) }
                Result.success(film)
            } else {
                Result.failure(Exception("Фильм с id $id не найден"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFilmsByIds(ids: List<Int>): List<FilmUiModel> = withContext(Dispatchers.IO) {
        coroutineScope {
            ids.map { id ->
                async {
                    getFilmById(id).getOrNull()
                }
            }.mapNotNull { it.await() }
        }
    }
}