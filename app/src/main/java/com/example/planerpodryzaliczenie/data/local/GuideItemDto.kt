package com.example.planerpodryzaliczenie.data.local

import com.example.planerpodryzaliczenie.data.local.entity.GuideItemEntity
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import kotlinx.serialization.Serializable

@Serializable
data class GuideItemDto(
    val id: String,
    val city: String,
    val section: GuideSection,
    val category: String? = null,
    val title: String,
    val description: String,
    val lat: Double? = null,
    val lng: Double? = null,
    val phone: String? = null,
    val url: String? = null
)

fun GuideItemDto.toEntity() = GuideItemEntity(
    id = id,
    city = city,
    section = section,
    category = category,
    title = title,
    description = description,
    latitude = lat,
    longitude = lng,
    phone = phone,
    url = url
)
