package com.example.workmate_starwars.ui.model

data class CharacterUiModel(
    val id: Int,
    val name: String,
    val height: String,
    val mass: String,
    val hairColor: String,
    val skinColor: String,
    val eyeColor: String,
    val birthYear: String,
    val gender: String,
    val homeworld: Any,
    val films: List<Any>,
    val species: List<Any>,
    val vehicles: List<Any>,
    val starships: List<Any>,
    val created: String,
    val edited: String,
    val imageUrl: String
) {
    // Вспомогательные методы для удобной работы
    fun isEnriched(): Boolean = homeworld is PlanetUiModel

    fun getHomeworldAsString(): String = when (homeworld) {
        is String -> homeworld
        is PlanetUiModel -> homeworld.name
        else -> "Unknown"
    }

    fun getFilmsAsStrings(): List<String> = films.mapNotNull {
        when (it) {
            is String -> it
            is FilmUiModel -> it.title
            else -> null
        }
    }

    fun getSpeciesAsStrings(): List<String> = species.mapNotNull {
        when (it) {
            is String -> it
            is SpeciesUiModel -> it.name
            else -> null
        }
    }

    fun getVehiclesAsStrings(): List<String> = vehicles.mapNotNull {
        when (it) {
            is String -> it
            is VehicleUiModel -> it.name
            else -> null
        }
    }

    fun getStarshipsAsStrings(): List<String> = starships.mapNotNull {
        when (it) {
            is String -> it
            is StarshipUiModel -> it.name
            else -> null
        }
    }
}
