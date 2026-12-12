package me.xahepgomez.colombiaapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitedPlaceDao {
    @Query("SELECT * FROM visited_places ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VisitedPlaceEntity>>

    @Query("SELECT * FROM visited_places WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): VisitedPlaceEntity?

    @Query("SELECT COUNT(*) FROM visited_places")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(entity: VisitedPlaceEntity)

    @Upsert
    suspend fun upsertAll(entities: List<VisitedPlaceEntity>)

    @Query("DELETE FROM visited_places WHERE id = :id")
    suspend fun deleteById(id: String)
}
