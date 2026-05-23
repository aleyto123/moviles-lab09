package com.tecsup.lab09.data.network

import com.tecsup.lab09.data.model.GameModel
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PlayStationApiService {
    @GET("games")
    suspend fun getGames(): List<GameModel>

    @GET("games/{id}")
    suspend fun getGameById(@Path("id") id: Int): GameModel

    @GET("games")
    suspend fun searchGamesByName(@Query("name") name: String): List<GameModel>

    @GET("games")
    suspend fun searchGamesByGenre(@Query("genre") genre: String): List<GameModel>
}
