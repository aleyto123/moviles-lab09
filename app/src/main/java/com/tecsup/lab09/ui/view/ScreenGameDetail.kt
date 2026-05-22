package com.tecsup.lab09.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.tecsup.lab09.ui.viewmodel.GameViewModel

@Composable
fun ScreenGameDetail(navController: NavHostController, viewModel: GameViewModel, gameId: Int) {
    val game by viewModel.selectedGame.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.fetchGameById(gameId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        game?.let {
            Text(text = "Título: ${it.title}")
            Text(text = "Plataforma: ${it.platform}")
            Text(text = "Desarrollador: ${it.developer}")
            Text(text = "Lanzamiento: ${it.releaseDate}")
            Spacer(modifier = Modifier.height(16.dp))
        } ?: Text("Cargando detalles...")

        Button(onClick = { navController.popBackStack() }) {
            Text("Volver")
        }
    }
}
