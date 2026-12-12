package me.xahepgomez.colombiaapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [VisitedPlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ColombiaDatabase : RoomDatabase() {
    abstract fun visitedPlaceDao(): VisitedPlaceDao
}
