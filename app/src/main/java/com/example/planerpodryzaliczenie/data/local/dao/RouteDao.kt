package com.example.planerpodryzaliczenie.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.planerpodryzaliczenie.data.local.entity.RouteEntity

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes WHERE tripId = :tripId AND dayNumber = :day AND profile = :profile")
    suspend fun getRoute(tripId: Long, day: Int, profile: String): RouteEntity?

    @Upsert
    suspend fun upsertRoute(route: RouteEntity)
}
