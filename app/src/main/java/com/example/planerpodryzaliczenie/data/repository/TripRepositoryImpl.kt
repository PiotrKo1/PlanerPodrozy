package com.example.planerpodryzaliczenie.data.repository

import com.example.planerpodryzaliczenie.data.local.dao.PlaceDao
import com.example.planerpodryzaliczenie.data.local.dao.TripDao
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.toDomain
import com.example.planerpodryzaliczenie.data.local.toEntity
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao,
    private val placeDao: PlaceDao
) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> =
        tripDao.observeTrips().map { list -> list.map { it.toDomain() } }

    override fun observeTripDetails(id: Long): Flow<TripDetails?> =
        tripDao.observeTripWithPlaces(id).map { relation ->
            relation?.let {
                TripDetails(
                    trip = it.trip.toDomain(),
                    places = it.places
                        .sortedWith(compareBy<PlaceEntity>({ p -> p.dayNumber }, { p -> p.orderIndex }))
                        .map { p -> p.toDomain() }
                )
            }
        }

    override suspend fun getTrip(id: Long): Trip? = tripDao.getTrip(id)?.toDomain()

    override suspend fun saveTrip(trip: Trip): Long {
        val rowId = tripDao.upsertTrip(trip.toEntity())
        return if (rowId == -1L) trip.id else rowId
    }

    override suspend fun deleteTrip(trip: Trip) {
        tripDao.deleteTrip(trip.toEntity())
    }

    override suspend fun getPlace(id: Long): Place? = placeDao.getPlace(id)?.toDomain()

    override suspend fun savePlace(place: Place): Long {
        val rowId = placeDao.upsertPlace(place.toEntity())
        return if (rowId == -1L) place.id else rowId
    }

    override suspend fun deletePlace(place: Place) {
        placeDao.deletePlace(place.toEntity())
    }
}
