package com.tecsup.lab09.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "games_table")
data class GameModel(
    @PrimaryKey
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("platform") val platform: String,
    @SerializedName("releaseDate") val releaseDate: String,
    @SerializedName("developer") val developer: String,
    @SerializedName("genre") val genre: List<String>? = emptyList(),
    @SerializedName("image") val image: String? = ""
)
