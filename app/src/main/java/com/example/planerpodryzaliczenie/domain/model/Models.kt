package com.example.planerpodryzaliczenie.domain.model

import java.time.LocalDate

data class Trip(
    val id: Long = 0,
    val name: String,
    val destination: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)

enum class PlaceCategory(val label: String) {
    ZABYTEK("Zabytek"),
    MUZEUM("Muzeum"),
    PARK("Park i natura"),
    JEDZENIE("Jedzenie"),
    NOCLEG("Nocleg"),
    TRANSPORT("Transport"),
    INNE("Inne")
}

enum class GuideSection(val label: String) {
    ATRAKCJE("Atrakcje"),
    TRANSPORT("Transport"),
    INFORMACJA("Informacja"),
    ALARMOWE("Alarmowe")
}

data class Place(
    val id: Long = 0,
    val tripId: Long,
    val name: String,
    val description: String = "",
    val category: PlaceCategory = PlaceCategory.INNE,
    val lat: Double,
    val lng: Double,
    val dayNumber: Int = 1,
    val orderIndex: Int = 0,
    val visited: Boolean = false
)

data class TripDetails(val trip: Trip, val places: List<Place>)

data class GeoPoint(val lat: Double, val lng: Double)

data class RouteInfo(
    val distanceMeters: Double,
    val durationSeconds: Double,
    val points: List<GeoPoint>
)
