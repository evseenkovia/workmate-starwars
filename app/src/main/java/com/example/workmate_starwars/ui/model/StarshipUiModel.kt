package com.example.workmate_starwars.ui.model

data class StarshipUiModel(
    val id: Int,
    val name: String,
    val model: String,
    val manufacturer: String,
    val costInCredits: String,
    val length: String,
    val maxSpeed: String,
    val crew: String,
    val passengers: String,
    val cargoCapacity: String,
    val hyperdriveRating: String,
    val starshipClass: String
)
