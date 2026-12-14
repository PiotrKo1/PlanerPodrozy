package com.example.planerpodryzaliczenie.ui.trips

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planerpodryzaliczenie.domain.model.GeoPoint
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.TripDetails
import com.example.planerpodryzaliczenie.domain.util.Geo
import com.example.planerpodryzaliczenie.ui.components.EmojiBadge
import com.example.planerpodryzaliczenie.ui.components.EmptyState
import com.example.planerpodryzaliczenie.ui.components.StatusChip
import com.example.planerpodryzaliczenie.ui.components.categoryColor
import com.example.planerpodryzaliczenie.ui.components.cityFlag
import com.example.planerpodryzaliczenie.ui.components.cityGradient
import com.example.planerpodryzaliczenie.ui.components.emoji
import com.example.planerpodryzaliczenie.ui.components.formatDayDate
import com.example.planerpodryzaliczenie.ui.components.formatKm
import com.example.planerpodryzaliczenie.ui.components.formatTripDates
import com.example.planerpodryzaliczenie.ui.components.formatTripStatus
import com.example.planerpodryzaliczenie.ui.components.tripDays
import com.example.planerpodryzaliczenie.ui.components.tripStatus

@Composable
fun TripDetailScreen(
    onEditTrip: (Long) -> Unit,
    onAddPlace: (Long) -> Unit,
    onEditPlace: (Long, Long) -> Unit,
    onOpenMap: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: TripDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.shareEvents.collect { event ->
            when (event) {
                is ShareEvent.Text -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.title)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    context.startActivity(Intent.createChooser(intent, "Udostępnij plan"))
                }
                is ShareEvent.FileWithText -> {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_SUBJECT, event.title)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Udostępnij plik planu"))
                }
                is ShareEvent.Error -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    TripDetailContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onShareText = viewModel::shareAsText,
        onShareFile = viewModel::shareAsFile,
        onEditTrip = { onEditTrip(viewModel.tripId) },
        onAddPlace = { onAddPlace(viewModel.tripId) },
        onEditPlace = { place -> onEditPlace(viewModel.tripId, place.id) },
        onOpenMap = { onOpenMap(viewModel.tripId) },
        onToggleVisited = viewModel::toggleVisited,
        onDeletePlace = viewModel::deletePlace,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailContent(
    state: TripDetailUiState,
    snackbarHostState: SnackbarHostState,
    onShareText: () -> Unit,
    onShareFile: () -> Unit,
    onEditTrip: () -> Unit,
    onAddPlace: () -> Unit,
    onEditPlace: (Place) -> Unit,
    onOpenMap: () -> Unit,
    onToggleVisited: (Place) -> Unit,
    onDeletePlace: (Place) -> Unit,
    onBack: () -> Unit
) {
    val details = state.details
    var shareMenuOpen by remember { mutableStateOf(false) }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Plan podróży") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                    }
                },
                actions = {
                    IconButton(onClick = onEditTrip) {
                        Icon(Icons.Default.Edit, contentDescription = "Edytuj plan")
                    }
                    Box {
                        IconButton(onClick = { shareMenuOpen = true }) {
                            Icon(Icons.Default.Share, contentDescription = "Udostępnij plan")
                        }
                        DropdownMenu(expanded = shareMenuOpen, onDismissRequest = { shareMenuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Udostępnij jako tekst") },
                                onClick = {
                                    shareMenuOpen = false
                                    onShareText()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Udostępnij plik planu") },
                                onClick = {
                                    shareMenuOpen = false
                                    onShareFile()
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddPlace,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Dodaj atrakcję") }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                CircularProgressIndicator()
            }
            details == null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) {
                EmptyState(emoji = "🧭", title = "Nie znaleziono planu", message = "Ten plan mógł zostać usunięty.")
            }
            else -> {
                val byDay = details.places.groupBy { it.dayNumber }
                val lastDay = maxOf(
                    tripDays(details.trip.startDate, details.trip.endDate),
                    details.places.maxOfOrNull { it.dayNumber } ?: 1
                )
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = padding.calculateTopPadding() + 4.dp,
                        bottom = padding.calculateBottomPadding() + 96.dp
                    )
                ) {
                    item(key = "hero") { TripHero(details, onOpenMap) }
                    if (details.places.isEmpty()) {
                        item(key = "empty") {
                            EmptyState(
                                emoji = "🗺️",
                                title = "Pusty plan",
                                message = "Dodaj atrakcje z katalogu miasta albo wybierz własne miejsce na mapie."
                            )
                        }
                    } else {
                        (1..lastDay).forEach { day ->
                            val places = byDay[day].orEmpty().sortedBy { it.orderIndex }
                            item(key = "day-$day") {
                                DayHeader(day = day, date = formatDayDate(day, details.trip.startDate), count = places.size)
                            }
                            if (places.isEmpty()) {
                                item(key = "free-$day") { FreeDayRow() }
                            } else {
                                itemsIndexed(places, key = { _, place -> place.id }) { index, place ->
                                    val fromPrevious = if (index > 0) {
                                        val previous = places[index - 1]
                                        Geo.distanceMeters(
                                            GeoPoint(previous.lat, previous.lng),
                                            GeoPoint(place.lat, place.lng)
                                        )
                                    } else null
                                    TimelinePlaceRow(
                                        place = place,
                                        number = index + 1,
                                        isFirst = index == 0,
                                        isLast = index == places.lastIndex,
                                        fromPreviousMeters = fromPrevious,
                                        onClick = { onEditPlace(place) },
                                        onToggleVisited = { onToggleVisited(place) },
                                        onDelete = { onDeletePlace(place) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TripHero(details: TripDetails, onOpenMap: () -> Unit) {
    val trip = details.trip
    val totalMeters = details.places.groupBy { it.dayNumber }.values.sumOf { dayPlaces ->
        Geo.pathLengthMeters(dayPlaces.sortedBy { it.orderIndex }.map { GeoPoint(it.lat, it.lng) })
    }
    val visited = details.places.count { it.visited }
    val total = details.places.size
    Card(shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(cityGradient(trip.destination))
        ) {
            Text(
                cityFlag(trip.destination),
                fontSize = 96.sp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 4.dp)
                    .alpha(0.3f)
                    .clearAndSetSemantics { }
            )
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusChip(formatTripStatus(tripStatus(trip.startDate, trip.endDate)))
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
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatTripDates(trip.startDate, trip.endDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HeroStat(value = "$total", label = "atrakcji", modifier = Modifier.weight(1f))
                    HeroStat(value = formatKm(totalMeters), label = "w linii prostej", modifier = Modifier.weight(1f))
                    HeroStat(value = "$visited/$total", label = "odwiedzone", modifier = Modifier.weight(1f))
                }
                if (total > 0) {
                    LinearProgressIndicator(
                        progress = { visited.toFloat() / total },
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .semantics { contentDescription = "Odwiedzono $visited z $total atrakcji" }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onOpenMap,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0B5CD5)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Place, contentDescription = null)
                    Text("Mapa i trasa", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.18f),
        contentColor = Color.White,
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DayHeader(day: Int, date: String, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
            Text(
                "DZIEŃ $day",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            date,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            Text(
                if (count == 1) "1 miejsce" else "$count miejsc",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FreeDayRow() {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("☕", fontSize = 22.sp, modifier = Modifier.clearAndSetSemantics { })
            Spacer(Modifier.width(12.dp))
            Text(
                "Wolny dzień – dodaj atrakcje przyciskiem na dole",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimelinePlaceRow(
    place: Place,
    number: Int,
    isFirst: Boolean,
    isLast: Boolean,
    fromPreviousMeters: Double?,
    onClick: () -> Unit,
    onToggleVisited: () -> Unit,
    onDelete: () -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val dotColor = categoryColor(place.category)
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .drawBehind {
                    val x = size.width / 2
                    val top = if (isFirst) size.height / 2 else 0f
                    val bottom = if (isLast) size.height / 2 else size.height
                    drawLine(lineColor, Offset(x, top), Offset(x, bottom), strokeWidth = 3.dp.toPx())
                }
        ) {
            Surface(
                shape = CircleShape,
                color = if (place.visited) dotColor.copy(alpha = 0.45f) else dotColor,
                border = BorderStroke(3.dp, MaterialTheme.colorScheme.background),
                modifier = Modifier
                    .size(32.dp)
                    .clearAndSetSemantics { }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        if (place.visited) "✓" else "$number",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 6.dp)
        ) {
            if (fromPreviousMeters != null) {
                Text(
                    "↓ ${formatKm(fromPreviousMeters)} od poprzedniej",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
            }
            ElevatedCard(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmojiBadge(emoji = place.category.emoji, background = dotColor.copy(alpha = 0.15f))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            place.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textDecoration = if (place.visited) TextDecoration.LineThrough else null
                        )
                        Text(
                            if (place.description.isBlank()) place.category.label
                            else "${place.category.label} · ${place.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Checkbox(
                        checked = place.visited,
                        onCheckedChange = { onToggleVisited() },
                        modifier = Modifier.semantics { contentDescription = "Odwiedzone: ${place.name}" }
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Usuń atrakcję ${place.name}")
                    }
                }
            }
        }
    }
}
