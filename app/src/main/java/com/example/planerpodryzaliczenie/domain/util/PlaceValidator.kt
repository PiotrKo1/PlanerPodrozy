package com.example.planerpodryzaliczenie.domain.util

import javax.inject.Inject

data class PlaceFormErrors(
    val name: String? = null,
    val lat: String? = null,
    val lng: String? = null,
    val day: String? = null
) {
    val hasErrors: Boolean get() = name != null || lat != null || lng != null || day != null
}

class PlaceValidator @Inject constructor() {
    fun validate(name: String, lat: String, lng: String, day: String, maxDay: Int): PlaceFormErrors {
        val latValue = lat.replace(',', '.').toDoubleOrNull()
        val lngValue = lng.replace(',', '.').toDoubleOrNull()
        val dayValue = day.toIntOrNull()
        return PlaceFormErrors(
            name = when {
                name.isBlank() -> "Podaj nazwę atrakcji"
                name.trim().length > 80 -> "Nazwa może mieć najwyżej 80 znaków"
                else -> null
            },
            lat = if (latValue == null || latValue !in -90.0..90.0) "Szerokość od -90 do 90" else null,
            lng = if (lngValue == null || lngValue !in -180.0..180.0) "Długość od -180 do 180" else null,
            day = if (dayValue == null || dayValue !in 1..maxDay) "Dzień od 1 do $maxDay" else null
        )
    }
}
