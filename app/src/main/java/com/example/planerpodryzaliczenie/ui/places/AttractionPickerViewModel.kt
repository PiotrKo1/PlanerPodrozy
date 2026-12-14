package com.example.planerpodryzaliczenie.ui.places

import android.database.sqlite.SQLiteException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.repository.GuideRepository
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import com.example.planerpodryzaliczenie.ui.components.tripDays
import com.example.planerpodryzaliczenie.ui.navigation.AttractionPickerRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class AttractionPickerUiState(
    val isLoading: Boolean = true,
    val city: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val maxDay: Int = 1,
    val attractions: List<GuideItem> = emptyList(),
    val addedIds: Set<String> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AttractionPickerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val tripRepository: TripRepository,
    private val guideRepository: GuideRepository
) : ViewModel() {

    val tripId: Long = savedStateHandle.toRoute<AttractionPickerRoute>().tripId

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<AttractionPickerUiState> = tripRepository.observeTripDetails(tripId)
        .filterNotNull()
        .flatMapLatest { details ->
            guideRepository.observeSection(details.trip.destination, GuideSection.ATRAKCJE).map { items ->
                AttractionPickerUiState(
                    isLoading = false,
                    city = details.trip.destination,
                    startDate = details.trip.startDate,
                    maxDay = tripDays(details.trip.startDate, details.trip.endDate),
                    attractions = items.filter { it.lat != null && it.lng != null },
                    addedIds = details.places.mapNotNull { it.guideItemId }.toSet()
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AttractionPickerUiState())

    init {
        viewModelScope.launch { guideRepository.seedIfEmpty() }
    }

    fun addAttraction(item: GuideItem, day: Int) {
        val lat = item.lat ?: return
        val lng = item.lng ?: return
        viewModelScope.launch {
            try {
                val places = tripRepository.observeTripDetails(tripId).first()?.places.orEmpty()
                val order = (places.filter { it.dayNumber == day }.maxOfOrNull { it.orderIndex } ?: -1) + 1
                tripRepository.savePlace(
                    Place(
                        tripId = tripId,
                        name = item.title,
                        description = item.description,
                        category = item.category ?: PlaceCategory.INNE,
                        lat = lat,
                        lng = lng,
                        dayNumber = day,
                        orderIndex = order,
                        guideItemId = item.id
                    )
                )
                _messages.emit("Dodano: ${item.title} (dzień $day)")
            } catch (e: SQLiteException) {
                _messages.emit("Nie udało się dodać atrakcji")
            }
        }
    }
}
