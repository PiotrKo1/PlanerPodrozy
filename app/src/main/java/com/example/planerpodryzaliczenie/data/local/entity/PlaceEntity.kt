package com.example.planerpodryzaliczenie.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory

@Entity(
    tableName = "places",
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
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val name: String,
    val description: String = "",
    val category: PlaceCategory,
    val latitude: Double,
    val longitude: Double,
    val dayNumber: Int = 1,
    val orderIndex: Int = 0,
    val visited: Boolean = false,
    val guideItemId: String? = null
)
