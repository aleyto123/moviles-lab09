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

    private val _gamesList = MutableStateFlow<List<GameModel>>(emptyList())
    val gamesList: StateFlow<List<GameModel>> = _gamesList.asStateFlow()

    private val _selectedGame = MutableStateFlow<GameModel?>(null)
    val selectedGame: StateFlow<GameModel?> = _selectedGame.asStateFlow()

    init {
        // Observar datos de Room en tiempo real
        viewModelScope.launch {
            repository.allGames.collectLatest { list ->
                _gamesList.value = list
            }
        }
        // Forzar actualización desde Retrofit
        fetchGamesRemote()
    }

    fun fetchGamesRemote() {
        viewModelScope.launch {
            repository.refreshGames()
        }
    }

    fun fetchGameById(id: Int) {
        viewModelScope.launch {
            _selectedGame.value = repository.getGameById(id)
        }
    }
}
