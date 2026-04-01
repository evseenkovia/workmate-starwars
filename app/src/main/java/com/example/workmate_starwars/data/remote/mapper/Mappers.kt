package com.example.workmate_starwars.data.remote.mapper

import com.example.workmate_starwars.data.remote.responses.CharacterResponse
import com.example.workmate_starwars.data.remote.responses.FilmResponse
import com.example.workmate_starwars.data.remote.responses.PlanetResponse
import com.example.workmate_starwars.data.remote.responses.SpeciesResponse
import com.example.workmate_starwars.data.remote.responses.StarshipResponse
import com.example.workmate_starwars.data.remote.responses.VehicleResponse
import com.example.workmate_starwars.ui.model.CharacterUiModel
import com.example.workmate_starwars.ui.model.FilmUiModel
import com.example.workmate_starwars.ui.model.PlanetUiModel
import com.example.workmate_starwars.ui.model.SpeciesUiModel
import com.example.workmate_starwars.ui.model.StarshipUiModel
import com.example.workmate_starwars.ui.model.VehicleUiModel

fun CharacterResponse.toBasicUiModel(): CharacterUiModel {
    val id = url?.trimEnd('/')?.split('/')?.lastOrNull()?.toIntOrNull() ?: 0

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
        homeworld = homeworld ?: "", // Сохраняем как строку URL
        films = films ?: emptyList(), // Сохраняем как список URL
        species = species ?: emptyList(), // Сохраняем как список URL
        vehicles = vehicles ?: emptyList(), // Сохраняем как список URL
        starships = starships ?: emptyList(), // Сохраняем как список URL
        created = created ?: "",
        edited = edited ?: "",
        imageUrl = "https://starwars-visualguide.com/assets/img/characters/$id.jpg"
    )
}

fun CharacterResponse.toEnrichedUiModel(
    homeworld: PlanetUiModel?,
    films: List<FilmUiModel>?,
    species: List<SpeciesUiModel>?,
    vehicles: List<VehicleUiModel>?,
    starships: List<StarshipUiModel>?
): CharacterUiModel {
    val id = url?.trimEnd('/')?.split('/')?.lastOrNull()?.toIntOrNull() ?: 0

    // Вспомогательная функция для форматирования текста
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
        homeworld = homeworld!!,
        films = films!!,
        species = species!!,
        vehicles = vehicles!!,
        starships = starships!!,
        created = created ?: "",
        edited = edited ?: "",
        imageUrl = "https://starwars-visualguide.com/assets/img/characters/$id.jpg"
    )
}

fun PlanetResponse.toUiModel(): PlanetUiModel {
    val id = url.substringAfterLast("/").substringBefore("/").toIntOrNull() ?: 0
    return PlanetUiModel(
        id = id,
        name = name,
        rotationPeriod = rotation_period,
        orbitalPeriod = orbital_period,
        diameter = diameter,
        climate = climate,
        gravity = gravity,
        terrain = terrain,
        surfaceWater = surface_water,
        population = population
    )
}

fun FilmResponse.toUiModel(): FilmUiModel {
    val id = url.substringAfterLast("/").substringBefore("/").toIntOrNull() ?: 0
    return FilmUiModel(
        id = id,
        title = title,
        episodeId = episode_id,
        director = director,
        producer = producer,
        releaseDate = release_date,
        openingCrawl = opening_crawl
    )
}

fun StarshipResponse.toUiModel(): StarshipUiModel {
    val id = url.substringAfterLast("/").substringBefore("/").toIntOrNull() ?: 0
    return StarshipUiModel(
        id = id,
        name = name,
        model = model,
        manufacturer = manufacturer,
        costInCredits = cost_in_credits,
        length = length,
        maxSpeed = max_atmosphering_speed,
        crew = crew,
        passengers = passengers,
        cargoCapacity = cargo_capacity,
        hyperdriveRating = hyperdrive_rating,
        starshipClass = starship_class
    )
}

fun VehicleResponse.toUiModel(): VehicleUiModel {
    val id = url.substringAfterLast("/").substringBefore("/").toIntOrNull() ?: 0
    return VehicleUiModel(
        id = id,
        name = name,
        model = model,
        manufacturer = manufacturer,
        costInCredits = cost_in_credits,
        length = length,
        maxSpeed = max_atmosphering_speed,
        crew = crew,
        passengers = passengers,
        cargoCapacity = cargo_capacity,
        vehicleClass = vehicle_class
    )
}

fun SpeciesResponse.toUiModel(): SpeciesUiModel {
    val id = url.substringAfterLast("/").substringBefore("/").toIntOrNull() ?: 0

    return SpeciesUiModel(
        id = id,
        name = name,
        classification = classification,
        designation = designation,
        averageHeight = average_height,
        averageLifespan = average_lifespan,
        language = language,
        homeworld = homeworld,
        eyeColors = eye_colors,
        hairColors = hair_colors,
        skinColors = skin_colors
    )
}


