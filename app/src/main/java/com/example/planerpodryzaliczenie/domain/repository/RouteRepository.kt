package com.example.planerpodryzaliczenie.domain.repository

import com.example.planerpodryzaliczenie.domain.model.RouteProfile
import com.example.planerpodryzaliczenie.domain.model.RouteResult

interface RouteRepository {
    suspend fun computeRoute(tripId: Long, day: Int, profile: RouteProfile): RouteResult
}
