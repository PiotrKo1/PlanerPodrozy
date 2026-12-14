package com.example.planerpodryzaliczenie.domain.model

enum class RouteProfile(val orsName: String, val label: String, val verb: String) {
    WALKING("foot-walking", "Pieszo", "pieszo"),
    CYCLING("cycling-regular", "Rowerem", "rowerem"),
    DRIVING("driving-car", "Autem", "autem")
}

sealed interface RouteResult {
    data class Online(val route: RouteInfo) : RouteResult
    data class Cached(val route: RouteInfo) : RouteResult
    data class StraightLine(val meters: Double) : RouteResult
    data object NotEnoughPlaces : RouteResult
    data class Failure(val message: String) : RouteResult
}
