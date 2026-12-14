package com.example.planerpodryzaliczenie.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class DirectionsRequest(val coordinates: List<List<Double>>)

@Serializable
data class DirectionsResponse(val features: List<RouteFeature>)

@Serializable
data class RouteFeature(val properties: RouteProperties, val geometry: RouteGeometry)

@Serializable
data class RouteProperties(val summary: RouteSummary)

@Serializable
data class RouteSummary(val distance: Double = 0.0, val duration: Double = 0.0)

@Serializable
data class RouteGeometry(val coordinates: List<List<Double>>)
