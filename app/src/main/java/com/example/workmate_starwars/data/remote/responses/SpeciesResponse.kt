package com.example.workmate_starwars.data.remote.responses

import kotlinx.serialization.Serializable

@Serializable
data class SpeciesResponse(
    val name: String,
    val classification: String,
    val designation: String,
    val average_height: String,
    val average_lifespan: String,
    val eye_colors: String,
    val hair_colors: String,
    val skin_colors: String,
    val language: String,
    val homeworld: String?,
    val people: List<String>,
    val films: List<String>,
    val created: String,
    val edited: String,
    val url: String
)