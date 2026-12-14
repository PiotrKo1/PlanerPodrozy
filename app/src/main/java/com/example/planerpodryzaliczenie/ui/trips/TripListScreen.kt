package com.example.planerpodryzaliczenie.ui.trips

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.ui.components.EmptyState
import com.example.planerpodryzaliczenie.ui.components.StatusChip
import com.example.planerpodryzaliczenie.ui.components.TripStatus
import com.example.planerpodryzaliczenie.ui.components.cityFlag
import com.example.planerpodryzaliczenie.ui.components.cityGradient
import com.example.planerpodryzaliczenie.ui.components.formatTripDates
import com.example.planerpodryzaliczenie.ui.components.formatTripStatus
import com.example.planerpodryzaliczenie.ui.components.tripStatus
import java.time.LocalDate

@Composable
fun TripListScreen(
    onTripClick: (Long) -> Unit,
    onAddTrip: () -> Unit,
    viewModel: TripListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importFrom) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    TripListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onImport = { importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
        onTripClick = onTripClick,
        onAddTrip = onAddTrip,
        onDelete = viewModel::delete
    )
}

@Composable
fun TripListContent(
    state: TripListUiState,
    snackbarHostState: SnackbarHostState,
    onImport: () -> Unit,
    onTripClick: (Long) -> Unit,
    onAddTrip: () -> Unit,
    onDelete: (Trip) -> Unit,
    today: LocalDate = LocalDate.now()
) {
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (state.trips.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onAddTrip,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nowa podróż") }
                )
            }
        }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            state.errorMessage != null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                EmptyState(emoji = "⚠️", title = "Coś poszło nie tak", message = state.errorMessage)
            }
            else -> {
                val (finished, active) = state.trips.partition {
                    tripStatus(it.startDate, it.endDate, today) == TripStatus.Finished
                }
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = padding.calculateTopPadding() + 12.dp,
                        bottom = padding.calculateBottomPadding() + 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "header") {
                        ListHeader(tripCount = state.trips.size, onImport = onImport)
                    }
                    if (state.trips.isEmpty()) {
                        item(key = "empty") {
                            EmptyState(
                                emoji = "✈️",
                                title = "Gdzie jedziemy?",
                                message = "Nie masz jeszcze żadnych planów. Zaplanuj pierwszą podróż albo zaimportuj plan od znajomego.",
                                action = {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(onClick = onAddTrip) { Text("Zaplanuj podróż") }
                                        OutlinedButton(onClick = onImport) { Text("Importuj") }
                                    }
                                }
                            )
                        }
                    }
                    if (active.isNotEmpty()) {
                        item(key = "active-label") { SectionLabel("Nadchodzące i trwające") }
                        items(active.sortedBy { it.startDate }, key = { it.id }) { trip ->
                            TripCard(
                                trip = trip,
                                status = tripStatus(trip.startDate, trip.endDate, today),
                                onClick = { onTripClick(trip.id) },
                                onDelete = { tripToDelete = trip }
                            )
                        }
                    }
                    if (finished.isNotEmpty()) {
                        item(key = "finished-label") { SectionLabel("Zakończone") }
                        items(finished.sortedByDescending { it.startDate }, key = { it.id }) { trip ->
                            TripCard(
                                trip = trip,
                                status = TripStatus.Finished,
                                onClick = { onTripClick(trip.id) },
                                onDelete = { tripToDelete = trip },
                                modifier = Modifier.alpha(0.75f)
                            )
                        }
                    }
                }
            }
        }
    }

    tripToDelete?.let { trip ->
        AlertDialog(
            onDismissRequest = { tripToDelete = null },
            title = { Text("Usunąć plan?") },
            text = { Text("Plan \"${trip.name}\" zostanie usunięty razem z atrakcjami.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(trip)
                    tripToDelete = null
                }) { Text("Usuń") }
            },
            dismissButton = {
                TextButton(onClick = { tripToDelete = null }) { Text("Anuluj") }
            }
        )
    }
}

@Composable
private fun ListHeader(tripCount: Int, onImport: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                "Cześć, podróżniku 👋",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Moje podróże", style = MaterialTheme.typography.headlineMedium)
            if (tripCount > 0) {
                Text(
                    "Zaplanowane podróże: $tripCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        FilledTonalButton(onClick = onImport) { Text("Importuj") }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun TripCard(
    trip: Trip,
    status: TripStatus,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(cityGradient(trip.destination))
        ) {
            Text(
                cityFlag(trip.destination),
                fontSize = 72.sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 8.dp)
                    .alpha(0.35f)
                    .clearAndSetSemantics { }
            )
            Column(Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(formatTripStatus(status))
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Usuń plan ${trip.name}",
                            tint = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    trip.destination.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    letterSpacing = 1.5.sp
                )
                Text(
                    trip.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 72.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    formatTripDates(trip.startDate, trip.endDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }
    }
}
