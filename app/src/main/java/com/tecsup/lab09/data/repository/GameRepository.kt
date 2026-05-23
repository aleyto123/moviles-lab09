package com.tecsup.lab09.data.repository

import android.util.Log
import com.tecsup.lab09.data.local.GameDao
import com.tecsup.lab09.data.model.GameModel
import com.tecsup.lab09.data.network.PlayStationApiService
import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val apiService: PlayStationApiService,
    private val gameDao: GameDao
) {
    val allGames: Flow<List<GameModel>> = gameDao.getAllGames()

    suspend fun refreshGames(): Result<Unit> {
        return try {
            val remoteGames = apiService.getGames()
            Log.d("API_SUCCESS", "Se recibieron ${remoteGames.size} juegos")
            gameDao.insertGames(remoteGames)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("API_ERROR", "Error al descargar juegos: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getGameById(id: Int): Result<GameModel?> {
        val cachedGame = gameDao.getGameById(id)
        if (cachedGame != null) return Result.success(cachedGame)

        return try {
            val remoteGame = apiService.getGameById(id)
            gameDao.insertGames(listOf(remoteGame))
            Result.success(remoteGame)
        } catch (e: Exception) {
            Log.e("API_ERROR", "Error al buscar juego $id: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun searchGamesByName(name: String): Result<List<GameModel>> {
        return try {
            Result.success(apiService.searchGamesByName(name))
        } catch (e: Exception) {
            Log.e("API_ERROR", "Error al buscar por nombre: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun searchGamesByGenre(genre: String): Result<List<GameModel>> {
        return try {
            Result.success(apiService.searchGamesByGenre(genre))
        } catch (e: Exception) {
            Log.e("API_ERROR", "Error al buscar por genero: ${e.message}")
            Result.failure(e)
        }
    }
}
