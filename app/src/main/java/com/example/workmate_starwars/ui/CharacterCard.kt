package com.example.workmate_starwars.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

//@Preview(showBackground = true)
//@Composable
//fun CharacterCardPreview() {
//    CharacterCard(
//        CharacterUiModel(
//            name = "Luke Skywalker",
//            height = 188,
//            mass = "77",
//            hairColor = "Blonde",
//            skinColor = "White"
//        ),
//        {}
//    )
//}


@Composable
fun CharacterCard(
    character: CharacterUiModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(),
        border = BorderStroke(1.dp, Color.Gray),
    ){
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(text = character.name.toString())
            Text(text = character.height.toString())
            Text(text = character.mass.toString())
            Text(text = character.hairColor.toString())
            Text(text = character.skinColor.toString())
        }
    }
}
