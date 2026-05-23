package com.tecsup.lab09.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tecsup.lab09.data.model.GameModel
import com.tecsup.lab09.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    private val _allGames = MutableStateFlow<List<GameModel>>(emptyList())

    private val _gamesList = MutableStateFlow<List<GameModel>>(emptyList())
    val gamesList: StateFlow<List<GameModel>> = _gamesList.asStateFlow()

    private val _availableGenres = MutableStateFlow<List<String>>(emptyList())
    val availableGenres: StateFlow<List<String>> = _availableGenres.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow("Todos")
    val selectedGenre: StateFlow<String> = _selectedGenre.asStateFlow()

    private val _selectedMenu = MutableStateFlow("Todos")
    val selectedMenu: StateFlow<String> = _selectedMenu.asStateFlow()

    private val _selectedGame = MutableStateFlow<GameModel?>(null)
    val selectedGame: StateFlow<GameModel?> = _selectedGame.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        // Observar datos de Room en tiempo real
        viewModelScope.launch {
            repository.allGames.collectLatest { list ->
                _allGames.value = list
                _availableGenres.value = list
                    .flatMap { it.genre }
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .sorted()
                applyFilters()
            }
        }
        // Forzar actualización desde Retrofit
        fetchGamesRemote()
    }

    fun fetchGamesRemote() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.refreshGames()
                .onFailure { error ->
                    _errorMessage.value = error.message ?: "No se pudo conectar con la API de PlayStation"
                }
            _isLoading.value = false
        }
    }

    fun fetchGameById(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getGameById(id)
                .onSuccess { game -> _selectedGame.value = game }
                .onFailure { error ->
                    _selectedGame.value = null
                    _errorMessage.value = error.message ?: "No se pudo cargar el detalle del juego"
                }
            _isLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
        applyFilters()
    }

    fun selectMenu(option: String) {
        _selectedMenu.value = option
        applyFilters()
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedGenre.value = "Todos"
        _selectedMenu.value = "Todos"
        applyFilters()
    }

    private fun applyFilters() {
        val query = _searchQuery.value.trim()
        val selectedGenre = _selectedGenre.value
        val selectedMenu = _selectedMenu.value

        _gamesList.value = _allGames.value.filter { game ->
            val matchesQuery = query.isBlank() ||
                    game.displayTitle.contains(query, ignoreCase = true) ||
                    game.displayDevelopers.contains(query, ignoreCase = true) ||
                    game.displayPublishers.contains(query, ignoreCase = true) ||
                    game.genre.any { it.contains(query, ignoreCase = true) }

            val matchesGenre = selectedGenre == "Todos" ||
                    game.genre.any { it.equals(selectedGenre, ignoreCase = true) }

            val matchesMenu = when (selectedMenu) {
                "Con imagen" -> !game.image.isNullOrBlank()
                "Sin imagen" -> game.image.isNullOrBlank()
                else -> true
            }

            matchesQuery && matchesGenre && matchesMenu
        }
    }
}
