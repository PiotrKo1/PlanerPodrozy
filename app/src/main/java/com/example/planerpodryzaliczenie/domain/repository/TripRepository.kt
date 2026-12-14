package com.example.planerpodryzaliczenie.domain.repository

import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>
    fun observeTripDetails(id: Long): Flow<TripDetails?>
    suspend fun getTrip(id: Long): Trip?
    suspend fun saveTrip(trip: Trip): Long
    suspend fun deleteTrip(trip: Trip)
    suspend fun getPlace(id: Long): Place?
    suspend fun savePlace(place: Place): Long
    suspend fun deletePlace(place: Place)
}
