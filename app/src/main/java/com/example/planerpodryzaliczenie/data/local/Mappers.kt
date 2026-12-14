package com.example.planerpodryzaliczenie.data.local

import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.entity.TripEntity
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.Trip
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
    visited = visited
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
    visited = visited
)
