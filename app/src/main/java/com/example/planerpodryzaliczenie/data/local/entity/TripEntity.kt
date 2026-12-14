package com.example.planerpodryzaliczenie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val destination: String,
    val startDate: Long,
    val endDate: Long,
    val updatedAt: Long = System.currentTimeMillis()
)
