package com.example.workmate_starwars.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.workmate_starwars.ui.details.CharacterDetailScreen
import com.example.workmate_starwars.ui.CharacterListScreen

data object CharacterList
data class CharacterDetail(val id: Int)

@Composable
fun StarWarsApp() {
    val backStack = remember { mutableStateListOf<Any>(CharacterList) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is CharacterList -> NavEntry(key) {
                    CharacterListScreen(onCharacterClick = { id ->
                        backStack.add(CharacterDetail(id))
                    })
                }

                is CharacterDetail -> NavEntry(key) {
                    CharacterDetailScreen(
                        characterId = key.id,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }

                else -> NavEntry(Unit) {
                    Text("Strange things happen these days...")
                }
            }
        },
    )
}