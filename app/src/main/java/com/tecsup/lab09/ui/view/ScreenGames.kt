package com.tecsup.lab09.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.tecsup.lab09.data.model.GameModel
import com.tecsup.lab09.ui.viewmodel.GameViewModel

@Composable
fun ScreenGames(navController: NavHostController, viewModel: GameViewModel) {
    val games by viewModel.gamesList.collectAsState()
    val genres by viewModel.availableGenres.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedGenre by viewModel.selectedGenre.collectAsState()
    val selectedMenu by viewModel.selectedMenu.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF101820), Color(0xFF17212B), Color(0xFF243447))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderSection(totalGames = games.size, onRefresh = viewModel::fetchGamesRemote)
            }

            item {
                SearchAndFilterSection(
                    searchQuery = searchQuery,
                    selectedMenu = selectedMenu,
                    selectedGenre = selectedGenre,
                    genres = genres,
                    onSearchChange = viewModel::updateSearchQuery,
                    onMenuSelected = viewModel::selectMenu,
                    onGenreSelected = viewModel::selectGenre,
                    onClearFilters = viewModel::clearFilters
                )
            }

            errorMessage?.let { message ->
                item {
                    ErrorSection(message = message, onRetry = viewModel::fetchGamesRemote)
                }
            }

            if (games.isEmpty() && !isLoading) {
                item {
                    EmptySection(onRetry = viewModel::fetchGamesRemote)
                }
            }

            items(games, key = { it.id }) { game ->
                GameCard(
                    game = game,
                    onClick = { navController.navigate("gameVer/${game.id}") }
                )
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFF67E8F9)
            )
        }
    }
}

@Composable
private fun HeaderSection(totalGames: Int, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        Text(
            text = "Catalogo PlayStation",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Retrofit + Room + MVVM | $totalGames juegos guardados",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFC7D2FE)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onRefresh) {
            Text("Actualizar desde API")
        }
    }
}

@Composable
private fun SearchAndFilterSection(
    searchQuery: String,
    selectedMenu: String,
    selectedGenre: String,
    genres: List<String>,
    onSearchChange: (String) -> Unit,
    onMenuSelected: (String) -> Unit,
    onGenreSelected: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Buscar por nombre, estudio o genero") }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Con imagen", "Sin imagen").forEach { option ->
                    FilterChip(
                        selected = selectedMenu == option,
                        onClick = { onMenuSelected(option) },
                        label = { Text(option) }
                    )
                }
            }

            Text(
                text = "Categorias",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF334155),
                fontWeight = FontWeight.Bold
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedGenre == "Todos",
                        onClick = { onGenreSelected("Todos") },
                        label = { Text("Todos") }
                    )
                }
                items(genres) { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { onGenreSelected(genre) },
                        label = { Text(genre) }
                    )
                }
            }

            Button(onClick = onClearFilters) {
                Text("Limpiar filtros")
            }
        }
    }
}

@Composable
private fun GameCard(game: GameModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = game.image ?: "https://via.placeholder.com/180x220.png?text=PlayStation",
                contentDescription = game.displayTitle,
                modifier = Modifier
                    .size(width = 112.dp, height = 138.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE2E8F0)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = game.displayTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = game.displayDevelopers,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF475569),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    game.genre.take(2).forEach { genre ->
                        AssistChip(onClick = {}, label = { Text(genre) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorSection(message: String, onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFFFFBEB),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "No se pudo actualizar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF92400E)
            )
            Text(text = message, color = Color(0xFF78350F))
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
private fun EmptySection(onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFE0F2FE),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "No hay juegos guardados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF075985)
            )
            Text(
                text = "Conectate a internet y descarga el catalogo desde la API publica.",
                color = Color(0xFF0C4A6E)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRetry) {
                Text("Cargar juegos")
            }
        }
    }
}
