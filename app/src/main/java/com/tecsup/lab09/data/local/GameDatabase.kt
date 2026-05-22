package com.tecsup.lab09.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.tecsup.lab09.data.model.GameModel

class Converters {
    @TypeConverter
    fun fromString(value: String?): List<String>? = value?.split(",")?.map { it.trim() }
    @TypeConverter
    fun fromList(list: List<String>?): String? = list?.joinToString(",")
}

@Database(entities = [GameModel::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
