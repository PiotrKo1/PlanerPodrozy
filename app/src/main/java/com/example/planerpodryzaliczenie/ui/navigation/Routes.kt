package com.example.planerpodryzaliczenie.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object TripListRoute

@Serializable
data class TripDetailRoute(val tripId: Long)

@Serializable
data class TripEditRoute(val tripId: Long = 0L)

@Serializable
data class PlaceEditRoute(
    val tripId: Long,
    val placeId: Long = 0L,
    val lat: String? = null,
    val lng: String? = null,
    val day: Int = 1
)

@Serializable
data class AttractionPickerRoute(val tripId: Long)

@Serializable
data class TripMapRoute(val tripId: Long)

@Serializable
object GuideRoute

@Serializable
object SettingsRoute
