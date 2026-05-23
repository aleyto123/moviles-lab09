package com.tecsup.lab09.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.tecsup.lab09.data.model.GameModel
import com.tecsup.lab09.ui.viewmodel.GameViewModel

@Composable
fun ScreenGameDetail(navController: NavHostController, viewModel: GameViewModel, gameId: Int) {
    val game by viewModel.selectedGame.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.fetchGameById(gameId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF111827), Color(0xFF1F2937), Color(0xFF334155))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Button(onClick = { navController.popBackStack() }) {
            Text("Volver a la lista")
        }

        when {
            isLoading && game == null -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color(0xFF67E8F9)
                )
            }

            game != null -> {
                GameDetailContent(game = game!!)
            }

            else -> {
                ErrorDetail(
                    message = errorMessage ?: "No se encontro informacion para este juego.",
                    onRetry = { viewModel.fetchGameById(gameId) }
                )
            }
        }
    }
}

@Composable
private fun GameDetailContent(game: GameModel) {
    AsyncImage(
        model = game.image ?: "https://via.placeholder.com/900x500.png?text=PlayStation",
        contentDescription = game.displayTitle,
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFCBD5E1)),
        contentScale = ContentScale.Crop
    )

    Text(
        text = game.displayTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        game.genre.take(3).forEach { genre ->
            AssistChip(onClick = {}, label = { Text(genre) })
        }
    }

    InfoCard(title = "Desarrolladores", value = game.displayDevelopers)
    InfoCard(title = "Editores", value = game.displayPublishers)
    InfoCard(title = "Generos", value = game.displayGenres)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Uso en el laboratorio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E3A8A)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Este registro se obtiene con Retrofit desde SampleAPIs, se guarda en Room y se muestra desde el ViewModel mediante StateFlow.",
                color = Color(0xFF1E40AF)
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun ErrorDetail(message: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Detalle no disponible",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF92400E)
            )
            Text(text = message, color = Color(0xFF78350F))
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRetry) {
                    Text("Reintentar")
                }
            }
        }
    }
}
