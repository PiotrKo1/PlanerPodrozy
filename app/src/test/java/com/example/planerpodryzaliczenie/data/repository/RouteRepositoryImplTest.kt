package com.example.planerpodryzaliczenie.data.repository

import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.model.RouteProfile
import com.example.planerpodryzaliczenie.domain.model.RouteResult
import com.example.planerpodryzaliczenie.testutil.FakePlaceDao
import com.example.planerpodryzaliczenie.testutil.FakeRouteDao
import com.example.planerpodryzaliczenie.testutil.OfflineOrsApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteRepositoryImplTest {

    private val rynek = PlaceEntity(id = 1, tripId = 1, name = "Rynek", category = PlaceCategory.ZABYTEK,
        latitude = 51.1100, longitude = 17.0320, dayNumber = 1, orderIndex = 0)
    private val hala = PlaceEntity(id = 2, tripId = 1, name = "Hala Stulecia", category = PlaceCategory.ZABYTEK,
        latitude = 51.1069, longitude = 17.0772, dayNumber = 1, orderIndex = 1)

    @Test
    fun jednoMiejsceToZaMaloNaTrase() = runTest {
        val repo = RouteRepositoryImpl(OfflineOrsApi(), FakePlaceDao(listOf(rynek)), FakeRouteDao(), "klucz")
        assertEquals(RouteResult.NotEnoughPlaces, repo.computeRoute(1, 1, RouteProfile.WALKING))
    }

    @Test
    fun bezSieciLiczyOdlegloscWLiniiProstej() = runTest {
        val repo = RouteRepositoryImpl(OfflineOrsApi(), FakePlaceDao(listOf(rynek, hala)), FakeRouteDao(), "klucz")
        val result = repo.computeRoute(1, 1, RouteProfile.WALKING)
        assertTrue(result is RouteResult.StraightLine)
        assertEquals(3177.0, (result as RouteResult.StraightLine).meters, 30.0)
    }

    @Test
    fun brakKluczaDajeKomunikat() = runTest {
        val repo = RouteRepositoryImpl(OfflineOrsApi(), FakePlaceDao(listOf(rynek, hala)), FakeRouteDao(), "")
        assertTrue(repo.computeRoute(1, 1, RouteProfile.WALKING) is RouteResult.Failure)
    }
}
