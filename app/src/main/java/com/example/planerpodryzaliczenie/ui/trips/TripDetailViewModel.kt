package com.example.planerpodryzaliczenie.ui.trips

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.planerpodryzaliczenie.data.share.TripShareRepository
import com.example.planerpodryzaliczenie.data.share.toShareText
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import com.example.planerpodryzaliczenie.ui.navigation.TripDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class TripDetailUiState(
    val isLoading: Boolean = true,
    val details: TripDetails? = null
)

sealed interface ShareEvent {
    data class Text(val title: String, val text: String) : ShareEvent
    data class FileWithText(val title: String, val text: String, val uri: Uri) : ShareEvent
    data class Error(val message: String) : ShareEvent
}

@HiltViewModel
class TripDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TripRepository,
    private val shareRepository: TripShareRepository
) : ViewModel() {

    val tripId: Long = savedStateHandle.toRoute<TripDetailRoute>().tripId

    val uiState: StateFlow<TripDetailUiState> = repository.observeTripDetails(tripId)
        .map { TripDetailUiState(isLoading = false, details = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripDetailUiState())

    private val _shareEvents = Channel<ShareEvent>(Channel.BUFFERED)
    val shareEvents: Flow<ShareEvent> = _shareEvents.receiveAsFlow()

    fun toggleVisited(place: Place) {
        viewModelScope.launch { repository.savePlace(place.copy(visited = !place.visited)) }
    }

    fun deletePlace(place: Place) {
        viewModelScope.launch { repository.deletePlace(place) }
    }

    fun shareAsText() {
        val details = uiState.value.details ?: return
        viewModelScope.launch {
            _shareEvents.send(ShareEvent.Text(details.trip.name, details.toShareText()))
        }
    }

    fun shareAsFile() {
        val details = uiState.value.details ?: return
        viewModelScope.launch {
            try {
                val uri = shareRepository.createShareFile(details)
                _shareEvents.send(ShareEvent.FileWithText(details.trip.name, details.toShareText(), uri))
            } catch (e: IOException) {
                _shareEvents.send(ShareEvent.Error("Nie udało się przygotować pliku planu"))
            }
        }
    }
}
