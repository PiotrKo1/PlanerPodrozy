package com.example.planerpodryzaliczenie.data.local

import com.example.planerpodryzaliczenie.data.local.entity.GuideItemEntity
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.entity.RouteEntity
import com.example.planerpodryzaliczenie.data.local.entity.TripEntity
import com.example.planerpodryzaliczenie.domain.model.GeoPoint
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.model.RouteInfo
import com.example.planerpodryzaliczenie.domain.model.Trip
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.time.LocalDate

fun TripEntity.toDomain() = Trip(
    id = id,
    name = name,
    destination = destination,
    startDate = LocalDate.ofEpochDay(startDate),
    endDate = LocalDate.ofEpochDay(endDate)
)

fun Trip.toEntity() = TripEntity(
    id = id,
    name = name,
    destination = destination,
    startDate = startDate.toEpochDay(),
    endDate = endDate.toEpochDay()
)

fun PlaceEntity.toDomain() = Place(
    id = id,
    tripId = tripId,
    name = name,
    description = description,
    category = category,
    lat = latitude,
    lng = longitude,
    dayNumber = dayNumber,
    orderIndex = orderIndex,
    visited = visited,
    guideItemId = guideItemId
)

fun Place.toEntity() = PlaceEntity(
    id = id,
    tripId = tripId,
    name = name,
    description = description,
    category = category,
    latitude = lat,
    longitude = lng,
    dayNumber = dayNumber,
    orderIndex = orderIndex,
    visited = visited,
    guideItemId = guideItemId
)

fun GuideItemEntity.toDomain() = GuideItem(
    id = id,
    city = city,
    section = section,
    category = PlaceCategory.entries.firstOrNull { it.name == category },
    title = title,
    description = description,
    lat = latitude,
    lng = longitude,
    phone = phone,
    url = url,
    isFavorite = isFavorite
)

fun RouteEntity.toDomain() = RouteInfo(
    distanceMeters = distanceMeters,
    durationSeconds = durationSeconds,
    points = Json.decodeFromString<List<List<Double>>>(geometryJson).map { GeoPoint(lat = it[1], lng = it[0]) }
)
