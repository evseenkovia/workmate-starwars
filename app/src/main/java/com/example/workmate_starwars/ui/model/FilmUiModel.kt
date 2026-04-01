package com.example.workmate_starwars.ui.model

data class FilmUiModel(
    val id: Int,
    val title: String,
    val episodeId: Int,
    val director: String,
    val producer: String,
    val releaseDate: String,
    val openingCrawl: String
)
