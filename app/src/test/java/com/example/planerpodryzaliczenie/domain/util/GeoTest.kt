package com.example.planerpodryzaliczenie.domain.util

import com.example.planerpodryzaliczenie.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Test

class GeoTest {

    @Test
    fun odlegloscPunktuOdSiebieToZero() {
        val p = GeoPoint(51.11, 17.032)
        assertEquals(0.0, Geo.distanceMeters(p, p), 0.001)
    }

    @Test
    fun jedenStopienSzerokosciToOkolo111Km() {
        val d = Geo.distanceMeters(GeoPoint(0.0, 0.0), GeoPoint(1.0, 0.0))
        assertEquals(111_195.0, d, 1.0)
    }

    @Test
    fun dlugoscTrasyToSumaOdcinkow() {
        val a = GeoPoint(0.0, 0.0)
        val b = GeoPoint(1.0, 0.0)
        val c = GeoPoint(2.0, 0.0)
        assertEquals(2 * Geo.distanceMeters(a, b), Geo.pathLengthMeters(listOf(a, b, c)), 0.001)
    }

    @Test
    fun trasaZJednegoPunktuMaZeroMetrow() {
        assertEquals(0.0, Geo.pathLengthMeters(listOf(GeoPoint(51.11, 17.03))), 0.0)
    }
}
