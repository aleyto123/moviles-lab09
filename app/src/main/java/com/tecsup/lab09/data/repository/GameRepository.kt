package com.tecsup.lab09.data.repository

import com.tecsup.lab09.data.local.GameDao
import com.tecsup.lab09.data.model.GameModel
import com.tecsup.lab09.data.network.PlayStationApiService
import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val apiService: PlayStationApiService,
    private val gameDao: GameDao
) {
    val allGames: Flow<List<GameModel>> = gameDao.getAllGames()

    suspend fun refreshGames() {
        try {
            val remoteGames = apiService.getGames()
            gameDao.insertGames(remoteGames)
        } catch (e: Exception) {
            // Manejo de errores (por ejemplo sin internet, se usan los datos locales previos)
        }
    }

    suspend fun getGameById(id: Int): GameModel? {
        return gameDao.getGameById(id) ?: try {
            apiService.getGameById(id)
        } catch (e: Exception) {
            null
        }
    }
}
