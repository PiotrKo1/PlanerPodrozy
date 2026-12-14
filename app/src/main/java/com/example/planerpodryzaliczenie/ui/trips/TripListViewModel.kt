package com.example.planerpodryzaliczenie.ui.trips

import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planerpodryzaliczenie.data.share.TripShareRepository
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.time.format.DateTimeParseException
import javax.inject.Inject

data class TripListUiState(
    val isLoading: Boolean = true,
    val trips: List<Trip> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class TripListViewModel @Inject constructor(
    private val repository: TripRepository,
    private val shareRepository: TripShareRepository
) : ViewModel() {

    val uiState: StateFlow<TripListUiState> = repository.observeTrips()
        .map { TripListUiState(isLoading = false, trips = it) }
        .catch { emit(TripListUiState(isLoading = false, errorMessage = "Nie udało się wczytać planów")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripListUiState())

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun delete(trip: Trip) {
        viewModelScope.launch { repository.deleteTrip(trip) }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch {
            val message = try {
                shareRepository.importFrom(uri)
                "Zaimportowano plan"
            } catch (e: IllegalArgumentException) {
                e.message ?: "Nieprawidłowy plik planu"
            } catch (e: SerializationException) {
                "To nie jest plik planu podróży"
            } catch (e: DateTimeParseException) {
                "Nieprawidłowe daty w pliku"
            } catch (e: IOException) {
                "Nie udało się odczytać pliku"
            } catch (e: SQLiteException) {
                "Błąd bazy danych podczas importu"
            }
            _messages.emit(message)
        }
    }
}
