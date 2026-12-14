package com.example.planerpodryzaliczenie.ui.places

import android.database.sqlite.SQLiteException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import com.example.planerpodryzaliczenie.domain.util.PlaceValidator
import com.example.planerpodryzaliczenie.ui.components.tripDays
import com.example.planerpodryzaliczenie.ui.navigation.PlaceEditRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaceFormState(
    val name: String = "",
    val description: String = "",
    val category: PlaceCategory = PlaceCategory.ZABYTEK,
    val day: String = "1",
    val lat: String = "",
    val lng: String = "",
    val maxDay: Int = 1,
    val visited: Boolean = false,
    val orderIndex: Int = -1,
    val nameError: String? = null,
    val latError: String? = null,
    val lngError: String? = null,
    val dayError: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class PlaceEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TripRepository,
    private val validator: PlaceValidator
) : ViewModel() {

    private val route = savedStateHandle.toRoute<PlaceEditRoute>()
    private val _state = MutableStateFlow(
        PlaceFormState(
            lat = route.lat.orEmpty(),
            lng = route.lng.orEmpty(),
            day = route.day.toString(),
            isEditing = route.placeId != 0L
        )
    )
    val state: StateFlow<PlaceFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getTrip(route.tripId)?.let { trip ->
                _state.update { it.copy(maxDay = tripDays(trip.startDate, trip.endDate)) }
            }
            if (route.placeId != 0L) {
                repository.getPlace(route.placeId)?.let { place ->
                    _state.update {
                        it.copy(
                            name = place.name,
                            description = place.description,
                            category = place.category,
                            day = place.dayNumber.toString(),
                            lat = place.lat.toString(),
                            lng = place.lng.toString(),
                            visited = place.visited,
                            orderIndex = place.orderIndex
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) = _state.update { it.copy(name = value, nameError = null) }
    fun onDescriptionChange(value: String) = _state.update { it.copy(description = value.take(500)) }
    fun onCategoryChange(value: PlaceCategory) = _state.update { it.copy(category = value) }
    fun onDayChange(value: String) = _state.update { it.copy(day = value.filter { c -> c.isDigit() }.take(2), dayError = null) }
    fun onLatChange(value: String) = _state.update { it.copy(lat = value, latError = null) }
    fun onLngChange(value: String) = _state.update { it.copy(lng = value, lngError = null) }
    fun onMessageShown() = _state.update { it.copy(message = null) }

    fun save() {
        val form = _state.value
        val errors = validator.validate(form.name, form.lat, form.lng, form.day, form.maxDay)
        if (errors.hasErrors) {
            _state.update {
                it.copy(nameError = errors.name, latError = errors.lat, lngError = errors.lng, dayError = errors.day)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            try {
                val day = form.day.toInt()
                val order = if (form.orderIndex >= 0) {
                    form.orderIndex
                } else {
                    val places = repository.observeTripDetails(route.tripId).first()?.places.orEmpty()
                    (places.filter { it.dayNumber == day }.maxOfOrNull { it.orderIndex } ?: -1) + 1
                }
                repository.savePlace(
                    Place(
                        id = route.placeId,
                        tripId = route.tripId,
                        name = form.name.trim(),
                        description = form.description.trim(),
                        category = form.category,
                        lat = form.lat.replace(',', '.').toDouble(),
                        lng = form.lng.replace(',', '.').toDouble(),
                        dayNumber = day,
                        orderIndex = order,
                        visited = form.visited
                    )
                )
                _state.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: SQLiteException) {
                _state.update { it.copy(isSaving = false, message = "Błąd bazy danych. Spróbuj ponownie.") }
            }
        }
    }
}
