package com.example.workmate_starwars.domain

import com.example.workmate_starwars.data.remote.mapper.toBasicUiModel
import com.example.workmate_starwars.data.remote.mapper.toEnrichedUiModel
import com.example.workmate_starwars.data.remote.responses.CharacterResponse
import com.example.workmate_starwars.data.remote.service.SwapiApiService
import com.example.workmate_starwars.ui.model.CharacterUiModel
import com.example.workmate_starwars.ui.model.PlanetUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class CharacterRepositoryImpl(
    private val apiService: SwapiApiService,
    private val planetRepository: PlanetRepository,
    private val filmRepository: FilmRepository,
    private val speciesRepository: SpeciesRepository,
    private val vehicleRepository: VehicleRepository,
    private val starshipRepository: StarshipRepository
) : CharacterRepository {

    // Приватный кэш для базовых моделей
    private val _cache = MutableStateFlow<Map<Int, CharacterUiModel>>(emptyMap())

    // Экспортируем readonly (для доступа к деталям)
    val cache: StateFlow<Map<Int, CharacterUiModel>> = _cache.asStateFlow()

    override fun getCharacterFromCache(id: Int): CharacterUiModel? = _cache.value[id]

    override suspend fun getById(id: Int): Result<CharacterUiModel> = withContext(Dispatchers.IO) {
        _cache.value[id]?.let { return@withContext Result.success(it) }

        val response = apiService.getCharacterById(id)

        if (response.isSuccessful && response.body() != null) {
            val characterResponse = response.body()!!
            // Обогащаем персонажа связанными данными
            val enrichedCharacter = enrichCharacter(characterResponse)
            updateCache(enrichedCharacter)
            Result.success(enrichedCharacter)
        } else {
            Result.failure(Exception("Персонаж с id = $id не найден"))
        }
    }

    override suspend fun search(query: String?): Result<List<CharacterUiModel>> =
        withContext(Dispatchers.IO) {
            val response = apiService.searchCharacters(query)
            if (response.isSuccessful && response.body() != null) {
                // Используем базовый маппер
                val newModels = response.body()?.results?.map { it.toBasicUiModel() } ?: emptyList()
                newModels.forEach { updateCache(it) }
                Result.success(newModels)
            } else {
                Result.failure(Exception("По запросу \"$query\" ничего не найдено"))
            }
        }

    override suspend fun getPage(page: Int): Result<List<CharacterUiModel>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCharacters(page)
            if (response.isSuccessful && response.body() != null) {
                // Используем базовый маппер
                val newModels = response.body()?.results?.map { it.toBasicUiModel() } ?: emptyList()
                newModels.forEach { updateCache(it) }
                Result.success(newModels)
            } else {
                Result.failure(Exception("Ошибка сервера"))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    // Метод для получения обогащенного персонажа (для экрана деталей)
    override suspend fun getEnrichedCharacter(id: Int): Result<CharacterUiModel> = withContext(Dispatchers.IO) {
        // Сначала проверяем, нет ли уже обогащенной версии в кэше
        _cache.value[id]?.let { cached ->
            // Проверяем, обогащен ли уже этот персонаж (есть ли объекты вместо URL)
            if (cached.homeworld is PlanetUiModel) {
                return@withContext Result.success(cached)
            }
        }

        val response = apiService.getCharacterById(id)

        if (response.isSuccessful && response.body() != null) {
            val characterResponse = response.body()!!
            val enrichedCharacter = enrichCharacter(characterResponse)
            updateCache(enrichedCharacter)
            Result.success(enrichedCharacter)
        } else {
            Result.failure(Exception("Персонаж с id = $id не найден"))
        }
    }

    // Приватный метод для обогащения персонажа связанными данными
    private suspend fun enrichCharacter(response: CharacterResponse): CharacterUiModel = coroutineScope {
        // Вспомогательная функция для извлечения ID из URL
        fun extractIdFromUrl(url: String?): Int? {
            return url?.trimEnd('/')?.split('/')?.lastOrNull()?.toIntOrNull()
        }

        // Параллельно загружаем все связанные данные
        val homeworldDeferred = async {
            extractIdFromUrl(response.homeworld)?.let { id ->
                planetRepository.getPlanetById(id).getOrNull()
            }
        }

        val filmsDeferred = async {
            response.films?.mapNotNull { url ->
                extractIdFromUrl(url)?.let { id ->
                    filmRepository.getFilmById(id).getOrNull()
                }
            }
        }

        val speciesDeferred = async {
            response.species?.mapNotNull { url ->
                extractIdFromUrl(url)?.let { id ->
                    speciesRepository.getSpeciesById(id).getOrNull()
                }
            }
        }

        val vehiclesDeferred = async {
            response.vehicles?.mapNotNull { url ->
                extractIdFromUrl(url)?.let { id ->
                    vehicleRepository.getVehicleById(id).getOrNull()
                }
            }
        }

        val starshipsDeferred = async {
            response.starships?.mapNotNull { url ->
                extractIdFromUrl(url)?.let { id ->
                    starshipRepository.getStarshipById(id).getOrNull()
                }
            }
        }

        // Ждем результаты всех загрузок
        val homeworld = homeworldDeferred.await()
        val films = filmsDeferred.await()
        val species = speciesDeferred.await()
        val vehicles = vehiclesDeferred.await()
        val starships = starshipsDeferred.await()

        // Используем обогащенный маппер
        response.toEnrichedUiModel(
            homeworld = homeworld,
            films = films,
            species = species,
            vehicles = vehicles,
            starships = starships
        )
    }

    private fun updateCache(character: CharacterUiModel) {
        _cache.update { current ->
            current.toMutableMap().apply {
                put(character.id, character)
            }
        }
    }
}