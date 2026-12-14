package com.example.planerpodryzaliczenie.data.share

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.time.LocalDate
import javax.inject.Inject

interface TripShareRepository {
    suspend fun createShareFile(details: TripDetails): Uri
    suspend fun importFrom(uri: Uri): Long
}

class TripShareRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tripRepository: TripRepository
) : TripShareRepository {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    override suspend fun createShareFile(details: TripDetails): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "plan-${details.trip.id}.json")
        file.writeText(json.encodeToString(details.toShared()))
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    override suspend fun importFrom(uri: Uri): Long {
        val shared = withContext(Dispatchers.IO) {
            val text = context.contentResolver.openInputStream(uri)?.use { it.readLimited(MAX_BYTES).decodeToString() }
                ?: throw IllegalArgumentException("Nie można otworzyć pliku")
            json.decodeFromString<SharedTrip>(text).validated()
        }
        val tripId = tripRepository.saveTrip(
            Trip(
                name = shared.name,
                destination = shared.destination,
                startDate = LocalDate.parse(shared.startDate),
                endDate = LocalDate.parse(shared.endDate)
            )
        )
        shared.places.forEach { p ->
            tripRepository.savePlace(
                Place(
                    tripId = tripId,
                    name = p.name,
                    description = p.description,
                    category = PlaceCategory.entries.firstOrNull { it.name == p.category } ?: PlaceCategory.INNE,
                    lat = p.lat,
                    lng = p.lng,
                    dayNumber = p.day,
                    orderIndex = p.order,
                    guideItemId = p.guideItemId
                )
            )
        }
        return tripId
    }

    private fun SharedTrip.validated(): SharedTrip {
        require(schemaVersion == 1) { "Nieobsługiwana wersja pliku" }
        require(name.isNotBlank() && name.length <= 60) { "Nieprawidłowa nazwa planu" }
        require(places.size <= 200) { "Za dużo atrakcji w pliku" }
        val start = LocalDate.parse(startDate)
        val end = LocalDate.parse(endDate)
        require(!end.isBefore(start)) { "Nieprawidłowe daty planu" }
        places.forEach {
            require(it.name.isNotBlank() && it.name.length <= 80) { "Nieprawidłowa nazwa atrakcji" }
            require(it.lat in -90.0..90.0 && it.lng in -180.0..180.0) { "Nieprawidłowe współrzędne" }
            require(it.day in 1..60) { "Nieprawidłowy numer dnia" }
        }
        return this
    }

    private fun InputStream.readLimited(limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val chunk = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val n = read(chunk)
            if (n == -1) break
            total += n
            require(total <= limit) { "Plik jest za duży" }
            out.write(chunk, 0, n)
        }
        return out.toByteArray()
    }

    private companion object {
        const val MAX_BYTES = 1_000_000
    }
}
