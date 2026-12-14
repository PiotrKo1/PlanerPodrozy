package com.example.planerpodryzaliczenie.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places WHERE tripId = :tripId ORDER BY dayNumber, orderIndex")
    fun observePlaces(tripId: Long): Flow<List<PlaceEntity>>

    @Query("SELECT * FROM places WHERE tripId = :tripId AND dayNumber = :day ORDER BY orderIndex")
    suspend fun getPlacesForDay(tripId: Long, day: Int): List<PlaceEntity>

    @Query("SELECT * FROM places WHERE id = :id")
    suspend fun getPlace(id: Long): PlaceEntity?

    @Upsert
    suspend fun upsertPlace(place: PlaceEntity): Long

    @Delete
    suspend fun deletePlace(place: PlaceEntity)
}
