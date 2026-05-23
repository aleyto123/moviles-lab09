package com.tecsup.lab09.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "games_table")
data class GameModel(
    @PrimaryKey
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String? = null,
    @SerializedName("genre") val genre: List<String> = emptyList(),
    @SerializedName("developers") val developers: List<String> = emptyList(),
    @SerializedName("publishers") val publishers: List<String> = emptyList(),
    @SerializedName("image") val image: String? = null
) {
    val displayTitle: String
        get() = title?.takeIf { it.isNotBlank() } ?: "Juego sin titulo"

    val displayGenres: String
        get() = genre.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Sin generos registrados"

    val displayDevelopers: String
        get() = developers.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Desarrollador no disponible"

    val displayPublishers: String
        get() = publishers.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Publisher no disponible"
}
