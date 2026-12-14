package com.example.planerpodryzaliczenie.data.repository

import com.example.planerpodryzaliczenie.data.local.dao.PlaceDao
import com.example.planerpodryzaliczenie.data.local.dao.RouteDao
import com.example.planerpodryzaliczenie.data.local.entity.RouteEntity
import com.example.planerpodryzaliczenie.data.local.toDomain
import com.example.planerpodryzaliczenie.data.remote.OrsApi
import com.example.planerpodryzaliczenie.data.remote.dto.DirectionsRequest
import com.example.planerpodryzaliczenie.domain.model.GeoPoint
import com.example.planerpodryzaliczenie.domain.model.RouteProfile
import com.example.planerpodryzaliczenie.domain.model.RouteResult
import com.example.planerpodryzaliczenie.domain.repository.RouteRepository
import com.example.planerpodryzaliczenie.domain.util.Geo
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named

class RouteRepositoryImpl @Inject constructor(
    private val api: OrsApi,
    private val placeDao: PlaceDao,
    private val routeDao: RouteDao,
    @Named("orsApiKey") private val apiKey: String
) : RouteRepository {

    override suspend fun computeRoute(tripId: Long, day: Int, profile: RouteProfile): RouteResult {
        val places = placeDao.getPlacesForDay(tripId, day)
        if (places.size < 2) return RouteResult.NotEnoughPlaces
        val hash = places.joinToString("|") { "${it.latitude},${it.longitude}" }.hashCode()
        val straightLine = Geo.pathLengthMeters(places.map { GeoPoint(it.latitude, it.longitude) })

        if (apiKey.isBlank()) {
            return RouteResult.Failure("Brak klucza ORS_API_KEY w local.properties")
        }

        return try {
            val body = DirectionsRequest(places.map { listOf(it.longitude, it.latitude) })
            val feature = api.directions(profile.orsName, body).features.first()
            val entity = RouteEntity(
                tripId = tripId,
                dayNumber = day,
                profile = profile.orsName,
                distanceMeters = feature.properties.summary.distance,
                durationSeconds = feature.properties.summary.duration,
                geometryJson = Json.encodeToString(feature.geometry.coordinates),
                placesHash = hash,
                computedAt = System.currentTimeMillis()
            )
            routeDao.upsertRoute(entity)
            RouteResult.Online(entity.toDomain())
        } catch (e: IOException) {
            val cached = routeDao.getRoute(tripId, day, profile.orsName)
            if (cached != null && cached.placesHash == hash) RouteResult.Cached(cached.toDomain())
            else RouteResult.StraightLine(straightLine)
        } catch (e: HttpException) {
            RouteResult.Failure(
                when (e.code()) {
                    401, 403 -> "Nieprawidłowy klucz API tras"
                    404 -> "Nie da się wyznaczyć trasy między tymi punktami"
                    429 -> "Przekroczono limit zapytań – spróbuj za chwilę"
                    else -> "Serwer tras zwrócił błąd ${e.code()}"
                }
            )
        } catch (e: SerializationException) {
            RouteResult.Failure("Nieoczekiwana odpowiedź serwera tras")
        }
    }
}
