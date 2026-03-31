package com.example.workmate_starwars.data.remote.mapper

import com.example.workmate_starwars.data.remote.CharacterResponse
import com.example.workmate_starwars.ui.CharacterUiModel

fun CharacterResponse.toUiModel(): CharacterUiModel {
    val id = url?.trimEnd('/')?.split('/')?.lastOrNull()?.toIntOrNull() ?: 0

    // Вспомогательная функция для форматирования текста (Male, Blond и т.д.)
    fun String?.format(): String =
        this?.replaceFirstChar { it.uppercase() } ?: "Unknown"

    return CharacterUiModel(
        id = id,
        name = name ?: "Unknown",
        height = if (height != null && height != "unknown") "$height cm" else "Unknown",
        mass = if (mass != null && mass != "unknown") "$mass kg" else "Unknown",
        hairColor = hairColor.format(),
        skinColor = skinColor.format(),
        eyeColor = eyeColor.format(),
        birthYear = birthYear ?: "Unknown",
        gender = gender.format(),
        homeworld = homeworld ?: "",
        films = films ?: emptyList(),
        species = species ?: emptyList(),
        vehicles = vehicles ?: emptyList(),
        starships = starships ?: emptyList(),
        created = created ?: "",
        edited = edited ?: "",
        imageUrl = "https://starwars-visualguide.com"
    )
}
