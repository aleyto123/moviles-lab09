package com.tecsup.lab09.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tecsup.lab09.ui.viewmodel.GameViewModel

@Composable
fun ScreenGames(navController: NavHostController, viewModel: GameViewModel) {
    val games by viewModel.gamesList.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(games) { game ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { navController.navigate("gameVer/${game.id}") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = game.title)
                    Text(text = "Plataforma: ${game.platform}")
                }
            }
        }
    }
}
