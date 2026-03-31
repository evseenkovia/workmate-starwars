package com.example.workmate_starwars.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CharacterDetailScreen(characterId: Int) {
    Scaffold(
        modifier = Modifier,
        topBar = {},
    ) { innerPadding ->
        Box(
            modifier = Modifier.padding(innerPadding)
        ){
            Text("This is detail screen")
        }
    }
}