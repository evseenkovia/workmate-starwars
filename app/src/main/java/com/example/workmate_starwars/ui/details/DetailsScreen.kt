package com.example.workmate_starwars.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Rocket
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.workmate_starwars.ui.LoadingScreen
import com.example.workmate_starwars.ui.model.CharacterUiModel
import com.example.workmate_starwars.ui.model.PlanetUiModel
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
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Персонаж не найден")
                    }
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Основная информация
        item {
            InfoCard(
                title = "Основная информация",
                icon = Icons.Default.Person
            ) {
                InfoRow(label = "Рост", value = character.height)
                InfoRow(label = "Вес", value = character.mass)
                InfoRow(label = "Цвет волос", value = character.hairColor)
                InfoRow(label = "Цвет кожи", value = character.skinColor)
                InfoRow(label = "Цвет глаз", value = character.eyeColor)
                InfoRow(label = "Год рождения", value = character.birthYear)
                InfoRow(label = "Пол", value = character.gender)

                // Родная планета с дополнительной информацией, если доступна
                if (character.homeworld is PlanetUiModel) {
                    val planet = character.homeworld as PlanetUiModel
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Родная планета: ${planet.name}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    InfoRow(label = "Климат", value = planet.climate)
                    InfoRow(label = "Местность", value = planet.terrain)
                    InfoRow(label = "Население", value = planet.population)
                    InfoRow(label = "Диаметр", value = planet.diameter)
                    InfoRow(label = "Гравитация", value = planet.gravity)
                } else {
                    InfoRow(label = "Родная планета", value = character.getHomeworldAsString())
                }
            }
        }

        // Фильмы
        if (character.films.isNotEmpty()) {
            item {
                RelatedItemsCard(
                    title = "Фильмы",
                    icon = Icons.Default.LocalMovies,
                    items = character.getFilmsAsStrings()
                )
            }
        }

        // Виды
        if (character.species.isNotEmpty()) {
            item {
                RelatedItemsCard(
                    title = "Виды",
                    icon = Icons.Outlined.Category,
                    items = character.getSpeciesAsStrings()
                )
            }
        }

        // Транспорт
        if (character.vehicles.isNotEmpty()) {
            item {
                RelatedItemsCard(
                    title = "Транспорт",
                    icon = Icons.Default.ElectricCar,
                    items = character.getVehiclesAsStrings()
                )
            }
        }

        // Звездолеты
        if (character.starships.isNotEmpty()) {
            item {
                RelatedItemsCard(
                    title = "Звездолеты",
                    icon = Icons.Outlined.Rocket,
                    items = character.getStarshipsAsStrings()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun RelatedItemsCard(
    title: String,
    icon: ImageVector,
    items: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "(${items.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.width(20.dp)
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value.ifEmpty { "Неизвестно" },
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.width(48.dp),
            color = MaterialTheme.colorScheme.primary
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
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        ),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Назад",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    )
}