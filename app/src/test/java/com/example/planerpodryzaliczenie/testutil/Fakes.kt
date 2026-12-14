package com.example.planerpodryzaliczenie.testutil

import android.net.Uri
import com.example.planerpodryzaliczenie.data.local.dao.PlaceDao
import com.example.planerpodryzaliczenie.data.local.dao.RouteDao
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.entity.RouteEntity
import com.example.planerpodryzaliczenie.data.remote.OrsApi
import com.example.planerpodryzaliczenie.data.remote.dto.DirectionsRequest
import com.example.planerpodryzaliczenie.data.remote.dto.DirectionsResponse
import com.example.planerpodryzaliczenie.data.share.TripShareRepository
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

class FakeTripRepository(initial: List<Trip> = emptyList()) : TripRepository {
    private val trips = MutableStateFlow(initial)

    override fun observeTrips(): Flow<List<Trip>> = trips
    override fun observeTripDetails(id: Long): Flow<TripDetails?> =
        trips.map { list -> list.find { it.id == id }?.let { TripDetails(it, emptyList()) } }
    override suspend fun getTrip(id: Long): Trip? = trips.value.find { it.id == id }
    override suspend fun saveTrip(trip: Trip): Long {
        val id = if (trip.id == 0L) (trips.value.maxOfOrNull { it.id } ?: 0L) + 1 else trip.id
        trips.update { list -> list.filterNot { it.id == id } + trip.copy(id = id) }
        return id
    }
    override suspend fun deleteTrip(trip: Trip) {
        trips.update { list -> list.filterNot { it.id == trip.id } }
    }
    override suspend fun getPlace(id: Long): Place? = null
    override suspend fun savePlace(place: Place): Long = 0L
    override suspend fun deletePlace(place: Place) = Unit
}

class FakeTripShareRepository : TripShareRepository {
    override suspend fun createShareFile(details: TripDetails): Uri = throw IOException("brak w testach")
    override suspend fun importFrom(uri: Uri): Long = 0L
}

class FakePlaceDao(private val places: List<PlaceEntity>) : PlaceDao {
    override fun observePlaces(tripId: Long): Flow<List<PlaceEntity>> = MutableStateFlow(places)
    override suspend fun getPlacesForDay(tripId: Long, day: Int): List<PlaceEntity> =
        places.filter { it.tripId == tripId && it.dayNumber == day }.sortedBy { it.orderIndex }
    override suspend fun getPlace(id: Long): PlaceEntity? = places.find { it.id == id }
    override suspend fun upsertPlace(place: PlaceEntity): Long = place.id
    override suspend fun deletePlace(place: PlaceEntity) = Unit
}

class FakeRouteDao : RouteDao {
    val saved = mutableMapOf<String, RouteEntity>()
    override suspend fun getRoute(tripId: Long, day: Int, profile: String): RouteEntity? = saved["$tripId|$day|$profile"]
    override suspend fun upsertRoute(route: RouteEntity) {
        saved["${route.tripId}|${route.dayNumber}|${route.profile}"] = route
    }
}

class OfflineOrsApi : OrsApi {
    override suspend fun directions(profile: String, body: DirectionsRequest): DirectionsResponse =
        throw IOException("Brak sieci")
}
