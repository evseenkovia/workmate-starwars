package com.example.workmate_starwars.ui.model

data class SpeciesUiModel(
    val id: Int,
    val name: String,
    val classification: String,
    val designation: String,
    val averageHeight: String,
    val averageLifespan: String,
    val language: String,
    val homeworld: String?,
    val eyeColors: String,
    val hairColors: String,
    val skinColors: String
)
