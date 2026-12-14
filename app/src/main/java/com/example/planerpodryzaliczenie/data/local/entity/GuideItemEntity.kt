package com.example.planerpodryzaliczenie.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.planerpodryzaliczenie.domain.model.GuideSection

@Entity(tableName = "guide_items")
data class GuideItemEntity(
    @PrimaryKey val id: String,
    val section: GuideSection,
    val title: String,
    val description: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val phone: String? = null,
    val url: String? = null,
    val isFavorite: Boolean = false
)
