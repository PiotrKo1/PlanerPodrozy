package com.example.planerpodryzaliczenie.ui.guide

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planerpodryzaliczenie.domain.model.City
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.domain.repository.GuideRepository
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GuideUiState(
    val city: City = City.WROCLAW,
    val section: GuideSection = GuideSection.ATRAKCJE,
    val items: List<GuideItem> = emptyList(),
    val trips: List<Trip> = emptyList(),
    val isLoading: Boolean = true
)

private data class GuideSelection(
    val city: City = City.WROCLAW,
    val section: GuideSection = GuideSection.ATRAKCJE
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GuideViewModel @Inject constructor(
    private val guideRepository: GuideRepository,
    private val tripRepository: TripRepository
) : ViewModel() {

    private val selection = MutableStateFlow(GuideSelection())
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<GuideUiState> = selection
        .flatMapLatest { sel ->
            combine(
                guideRepository.observeSection(sel.city.label, sel.section),
                tripRepository.observeTrips()
            ) { items, trips ->
                GuideUiState(
                    city = sel.city,
                    section = sel.section,
                    items = items.sortedByDescending { it.isFavorite },
                    trips = trips,
                    isLoading = false
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GuideUiState())

    init {
        viewModelScope.launch { guideRepository.seedIfEmpty() }
    }

    fun selectCity(city: City) = selection.update { it.copy(city = city) }

    fun selectSection(section: GuideSection) = selection.update { it.copy(section = section) }

    fun toggleFavorite(item: GuideItem) {
        viewModelScope.launch { guideRepository.setFavorite(item.id, !item.isFavorite) }
    }

    fun addToTrip(item: GuideItem, trip: Trip) {
        val lat = item.lat ?: return
        val lng = item.lng ?: return
        viewModelScope.launch {
            try {
                val places = tripRepository.observeTripDetails(trip.id).first()?.places.orEmpty()
                val order = (places.filter { it.dayNumber == 1 }.maxOfOrNull { it.orderIndex } ?: -1) + 1
                tripRepository.savePlace(
                    Place(
                        tripId = trip.id,
                        name = item.title,
                        description = item.description,
                        category = item.category ?: PlaceCategory.INNE,
                        lat = lat,
                        lng = lng,
                        dayNumber = 1,
                        orderIndex = order,
                        guideItemId = item.id
                    )
                )
                _messages.emit("Dodano „${item.title}” do planu ${trip.name} (dzień 1)")
            } catch (e: SQLiteException) {
                _messages.emit("Nie udało się dodać atrakcji")
            }
        }
    }
}
