package com.example.planerpodryzaliczenie.data.share

import com.example.planerpodryzaliczenie.domain.model.TripDetails
import kotlinx.serialization.Serializable

@Serializable
data class SharedTrip(
    val schemaVersion: Int = 1,
    val name: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val places: List<SharedPlace>
)

@Serializable
data class SharedPlace(
    val name: String,
    val description: String = "",
    val category: String,
    val lat: Double,
    val lng: Double,
    val day: Int,
    val order: Int,
    val guideItemId: String? = null
)

fun TripDetails.toShared() = SharedTrip(
    name = trip.name,
    destination = trip.destination,
    startDate = trip.startDate.toString(),
    endDate = trip.endDate.toString(),
    places = places.map {
        SharedPlace(
            name = it.name,
            description = it.description,
            category = it.category.name,
            lat = it.lat,
            lng = it.lng,
            day = it.dayNumber,
            order = it.orderIndex,
            guideItemId = it.guideItemId
        )
    }
)

fun TripDetails.toShareText(): String = buildString {
    appendLine("${trip.name} – ${trip.destination}")
    appendLine("${trip.startDate} – ${trip.endDate}")
    places.groupBy { it.dayNumber }.toSortedMap().forEach { (day, list) ->
        appendLine()
        appendLine("Dzień $day:")
        list.forEachIndexed { index, place ->
            appendLine("${index + 1}. ${place.name} – https://www.google.com/maps/search/?api=1&query=${place.lat},${place.lng}")
        }
    }
    appendLine()
    append("Wysłano z aplikacji Planer Podróży")
}
