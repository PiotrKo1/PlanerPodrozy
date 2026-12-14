package com.example.planerpodryzaliczenie.domain.util

import java.time.LocalDate
import javax.inject.Inject

data class TripFormErrors(val name: String? = null, val dates: String? = null) {
    val hasErrors: Boolean get() = name != null || dates != null
}

class TripValidator @Inject constructor() {
    fun validate(name: String, start: LocalDate, end: LocalDate) = TripFormErrors(
        name = when {
            name.isBlank() -> "Podaj nazwę planu"
            name.trim().length !in 3..60 -> "Nazwa musi mieć od 3 do 60 znaków"
            else -> null
        },
        dates = if (end.isBefore(start)) "Data końca nie może być wcześniejsza niż początek" else null
    )
}
