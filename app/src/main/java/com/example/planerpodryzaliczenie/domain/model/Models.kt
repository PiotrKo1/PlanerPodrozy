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
    val visited: Boolean = false,
    val guideItemId: String? = null
)

enum class City(val label: String, val lat: Double, val lng: Double) {
    WROCLAW("Wrocław", 51.1100, 17.0320),
    PARYZ("Paryż", 48.8566, 2.3522),
    DREZNO("Drezno", 51.0504, 13.7373),
    GORLITZ("Görlitz", 51.1525, 14.9876),
    PRAGA("Praga", 50.0875, 14.4213);

    companion object {
        fun fromLabel(label: String): City = entries.firstOrNull { it.label == label } ?: WROCLAW
    }
}

data class GuideItem(
    val id: String,
    val city: String,
    val section: GuideSection,
    val category: PlaceCategory?,
    val title: String,
    val description: String,
    val lat: Double?,
    val lng: Double?,
    val phone: String?,
    val url: String?,
    val isFavorite: Boolean
)

data class TripDetails(val trip: Trip, val places: List<Place>)

data class GeoPoint(val lat: Double, val lng: Double)

data class RouteInfo(
    val distanceMeters: Double,
    val durationSeconds: Double,
    val points: List<GeoPoint>
)
