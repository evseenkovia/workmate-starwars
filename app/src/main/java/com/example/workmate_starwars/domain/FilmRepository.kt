package com.example.workmate_starwars.domain

import com.example.workmate_starwars.ui.model.FilmUiModel

interface FilmRepository {
    suspend fun getFilmById(id: Int): Result<FilmUiModel>
    fun getFilmFromCache(id: Int): FilmUiModel?
    suspend fun getFilmsByIds(ids: List<Int>): List<FilmUiModel>
}
