package com.example.workmate_starwars.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workmate_starwars.ui.CharacterUiModel
import com.example.workmate_starwars.ui.LoadingScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onBack: () -> Unit
) {
    val viewModel: DetailsViewModel = koinViewModel()

    // Загружаем данные при первом входе
    viewModel.loadCharacter(characterId)

    val state = viewModel.state.collectAsState()

    Scaffold(
        modifier = Modifier,
        topBar = {
            DetailsTopBar(
                characterName = state.value.character?.name,
                onBack = onBack
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding)
        ) {
            when {
                state.value.isLoading -> {
                    LoadingScreen()
                }
                state.value.error != null -> {
                    ErrorScreen(
                        error = state.value.error,
                        onRetry = { viewModel.loadCharacter(characterId) }
                    )
                }
                state.value.character != null -> {
                    val currentCharacter = state.value.character
                    currentCharacter?.let { CharacterDetailContent(character = it) }
                }
                else -> {
                    // Пустое состояние (не должно достигаться)
                    Text("Персонаж не найден")
                }
            }
        }
    }
}

@Composable
fun CharacterDetailContent(character: CharacterUiModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Основная информация
        item {
            Text(
                text = "Основная информация",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        item {
            InfoRow(label = "Рост", value = "${character.height} см")
            InfoRow(label = "Вес", value = "${character.mass} кг")
            InfoRow(label = "Цвет волос", value = character.hairColor)
            InfoRow(label = "Цвет кожи", value = character.skinColor)
            InfoRow(label = "Цвет глаз", value = character.eyeColor)
            InfoRow(label = "Год рождения", value = character.birthYear)
            InfoRow(label = "Пол", value = character.gender)
            InfoRow(label = "Родная планета", value = character.homeworld)
        }

        // Фильмы
        if (character.films.isNotEmpty()) {
            item {
                Text(
                    text = "Фильмы",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            items(character.films) { film ->
                Text(
                    text = "• $film",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }

        // Виды
        if (character.species.isNotEmpty()) {
            item {
                Text(
                    text = "Виды",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            items(character.species) { specie ->
                Text(
                    text = "• $specie",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }

        // Транспорт
        if (character.vehicles.isNotEmpty()) {
            item {
                Text(
                    text = "Транспорт",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            items(character.vehicles) { vehicle ->
                Text(
                    text = "• $vehicle",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }

        // Звездолеты
        if (character.starships.isNotEmpty()) {
            item {
                Text(
                    text = "Звездолеты",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
            }

            items(character.starships) { starship ->
                Text(
                    text = "• $starship",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }

        // Метаданные
        item {
            Text(
                text = "Информация о записи",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
        }

        item {
            InfoRow(label = "Создан", value = character.created)
            InfoRow(label = "Обновлен", value = character.edited)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifEmpty { "Неизвестно" },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun ErrorScreen(error: String?, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = error ?: "Неизвестная ошибка",
            color = MaterialTheme.colorScheme.error
        )
        // Можно добавить кнопку Retry
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsTopBar(
    characterName: String?,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = characterName ?: "Загрузка...",
                style = MaterialTheme.typography.titleLarge
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад"
                )
            }
        }
    )
}