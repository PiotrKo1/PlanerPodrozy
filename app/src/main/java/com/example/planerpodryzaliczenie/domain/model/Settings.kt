package com.example.planerpodryzaliczenie.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("Jak w systemie"),
    LIGHT("Jasny"),
    DARK("Ciemny")
}

data class AppSettings(
    val routeProfile: RouteProfile = RouteProfile.WALKING,
    val theme: ThemeMode = ThemeMode.SYSTEM
)
