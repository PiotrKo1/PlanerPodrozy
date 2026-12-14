package com.example.planerpodryzaliczenie.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.entity.TripEntity
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TripDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun zapisanyPlanJestNaLiscie() = runTest {
        db.tripDao().upsertTrip(TripEntity(name = "Wrocław", destination = "Wrocław", startDate = 0, endDate = 2))
        assertEquals(1, db.tripDao().observeTrips().first().size)
    }

    @Test
    fun usuniecieplanuUsuwaJegoAtrakcje() = runTest {
        val tripId = db.tripDao().upsertTrip(
            TripEntity(name = "Wrocław", destination = "Wrocław", startDate = 0, endDate = 2)
        )
        db.placeDao().upsertPlace(
            PlaceEntity(tripId = tripId, name = "Rynek", category = PlaceCategory.ZABYTEK, latitude = 51.11, longitude = 17.032)
        )
        db.tripDao().deleteTrip(db.tripDao().getTrip(tripId)!!)
        assertTrue(db.placeDao().observePlaces(tripId).first().isEmpty())
    }
}
