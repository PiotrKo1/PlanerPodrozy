package com.example.planerpodryzaliczenie.ui.trips

import android.database.sqlite.SQLiteException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import com.example.planerpodryzaliczenie.domain.util.TripValidator
import com.example.planerpodryzaliczenie.ui.navigation.TripEditRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TripFormState(
    val name: String = "",
    val destination: String = "Wrocław",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now().plusDays(2),
    val nameError: String? = null,
    val datesError: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class TripEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TripRepository,
    private val validator: TripValidator
) : ViewModel() {

    private val tripId = savedStateHandle.toRoute<TripEditRoute>().tripId
    private val _state = MutableStateFlow(TripFormState(isEditing = tripId != 0L))
    val state: StateFlow<TripFormState> = _state.asStateFlow()

    init {
        if (tripId != 0L) {
            viewModelScope.launch {
                repository.getTrip(tripId)?.let { trip ->
                    _state.update {
                        it.copy(
                            name = trip.name,
                            destination = trip.destination,
                            startDate = trip.startDate,
                            endDate = trip.endDate
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) = _state.update { it.copy(name = value, nameError = null) }

    fun onDestinationChange(value: String) = _state.update { it.copy(destination = value) }

    fun onDatesChange(start: LocalDate, end: LocalDate) =
        _state.update { it.copy(startDate = start, endDate = end, datesError = null) }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    fun save() {
        val form = _state.value
        val errors = validator.validate(form.name, form.startDate, form.endDate)
        if (errors.hasErrors) {
            _state.update { it.copy(nameError = errors.name, datesError = errors.dates) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                repository.saveTrip(
                    Trip(
                        id = tripId,
                        name = form.name.trim(),
                        destination = form.destination.trim(),
                        startDate = form.startDate,
                        endDate = form.endDate
                    )
                )
                _state.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: SQLiteException) {
                _state.update { it.copy(isSaving = false, message = "Błąd bazy danych. Spróbuj ponownie.") }
            }
        }
    }
}
