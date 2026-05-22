package com.tecsup.lab09.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.tecsup.lab09.data.model.GameModel
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games_table")
    fun getAllGames(): Flow<List<GameModel>>

    @Query("SELECT * FROM games_table WHERE id = :gameId")
    suspend fun getGameById(gameId: Int): GameModel?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameModel>)
}
