package com.example.planerpodryzaliczenie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "routes",
    primaryKeys = ["tripId", "dayNumber", "profile"],
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tripId")]
)
data class RouteEntity(
    val tripId: Long,
    val dayNumber: Int,
    val profile: String,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val geometryJson: String,
    val placesHash: Int,
    val computedAt: Long
)
