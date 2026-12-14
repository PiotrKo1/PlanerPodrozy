package com.example.planerpodryzaliczenie.ui.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.planerpodryzaliczenie.data.settings.SettingsRepository
import com.example.planerpodryzaliczenie.domain.model.City
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.RouteInfo
import com.example.planerpodryzaliczenie.domain.model.RouteProfile
import com.example.planerpodryzaliczenie.domain.model.RouteResult
import com.example.planerpodryzaliczenie.domain.repository.RouteRepository
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import com.example.planerpodryzaliczenie.ui.components.tripDays
import com.example.planerpodryzaliczenie.ui.navigation.TripMapRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class TripMapUiState(
    val isLoading: Boolean = true,
    val tripName: String = "",
    val city: City = City.WROCLAW,
    val startDate: LocalDate = LocalDate.now(),
    val maxDay: Int = 1,
    val selectedDay: Int = 1,
    val places: List<Place> = emptyList(),
    val hasLocationPermission: Boolean = false,
    val profile: RouteProfile = RouteProfile.WALKING,
    val route: RouteInfo? = null,
    val routeNote: String? = null,
    val isLoadingRoute: Boolean = false
)

private data class LocalMapState(
    val selectedDay: Int = 1,
    val hasLocationPermission: Boolean = false,
    val profile: RouteProfile = RouteProfile.WALKING,
    val route: RouteInfo? = null,
    val routeKey: String? = null,
    val routeNote: String? = null,
    val isLoadingRoute: Boolean = false
)

@HiltViewModel
class TripMapViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    tripRepository: TripRepository,
    private val routeRepository: RouteRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    val tripId: Long = savedStateHandle.toRoute<TripMapRoute>().tripId
    private val local = MutableStateFlow(LocalMapState())

    val uiState: StateFlow<TripMapUiState> =
        combine(tripRepository.observeTripDetails(tripId), local) { details, ui ->
            if (details == null) {
                TripMapUiState(isLoading = false)
            } else {
                val maxDay = tripDays(details.trip.startDate, details.trip.endDate)
                val day = ui.selectedDay.coerceIn(1, maxDay)
                val places = details.places.filter { it.dayNumber == day }
                val routeIsCurrent = ui.routeKey == routeKey(day, ui.profile, places)
                TripMapUiState(
                    isLoading = false,
                    tripName = details.trip.name,
                    city = City.fromLabel(details.trip.destination),
                    startDate = details.trip.startDate,
                    maxDay = maxDay,
                    selectedDay = day,
                    places = places,
                    hasLocationPermission = ui.hasLocationPermission,
                    profile = ui.profile,
                    route = if (routeIsCurrent) ui.route else null,
                    routeNote = if (routeIsCurrent) ui.routeNote else null,
                    isLoadingRoute = ui.isLoadingRoute
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripMapUiState())

    init {
        viewModelScope.launch {
            val profile = settingsRepository.settings.first().routeProfile
            local.update { it.copy(profile = profile) }
        }
    }

    fun onDayChange(day: Int) = local.update { it.copy(selectedDay = day) }

    fun onProfileChange(profile: RouteProfile) = local.update { it.copy(profile = profile) }

    fun onPermissionResult(granted: Boolean) = local.update { it.copy(hasLocationPermission = granted) }

    fun computeRoute() {
        val current = uiState.value
        val key = routeKey(current.selectedDay, current.profile, current.places)
        viewModelScope.launch {
            local.update { it.copy(isLoadingRoute = true) }
            val result = routeRepository.computeRoute(tripId, current.selectedDay, current.profile)
            local.update {
                val base = it.copy(isLoadingRoute = false, routeKey = key)
                when (result) {
                    is RouteResult.Online -> base.copy(route = result.route, routeNote = null)
                    is RouteResult.Cached -> base.copy(route = result.route, routeNote = "Brak sieci – trasa zapisana wcześniej")
                    is RouteResult.StraightLine -> base.copy(route = null, routeNote = "Brak sieci – pokazuję odległość w linii prostej")
                    RouteResult.NotEnoughPlaces -> base.copy(route = null, routeNote = "Dodaj co najmniej 2 miejsca na ten dzień")
                    is RouteResult.Failure -> base.copy(route = null, routeNote = result.message)
                }
            }
        }
    }

    private fun routeKey(day: Int, profile: RouteProfile, places: List<Place>): String =
        "$day|${profile.name}|" + places.joinToString(";") { "${it.id}:${it.lat},${it.lng}" }
}
