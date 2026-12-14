package com.example.planerpodryzaliczenie.ui.guide

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planerpodryzaliczenie.domain.model.City
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import com.example.planerpodryzaliczenie.domain.model.Trip

@Composable
fun GuideScreen(viewModel: GuideViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    GuideContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onCitySelect = viewModel::selectCity,
        onSectionSelect = viewModel::selectSection,
        onToggleFavorite = viewModel::toggleFavorite,
        onAddToTrip = viewModel::addToTrip,
        onCall = { phone -> context.openIntent(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())) },
        onOpenUrl = { url -> context.openIntent(Intent(Intent.ACTION_VIEW, url.toUri())) },
        onShowOnMap = { item ->
            val label = Uri.encode(item.title)
            context.openIntent(Intent(Intent.ACTION_VIEW, "geo:${item.lat},${item.lng}?q=${item.lat},${item.lng}($label)".toUri()))
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideContent(
    state: GuideUiState,
    snackbarHostState: SnackbarHostState,
    onCitySelect: (City) -> Unit,
    onSectionSelect: (GuideSection) -> Unit,
    onToggleFavorite: (GuideItem) -> Unit,
    onAddToTrip: (GuideItem, Trip) -> Unit,
    onCall: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowOnMap: (GuideItem) -> Unit
) {
    var itemToAdd by remember { mutableStateOf<GuideItem?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Niezbędnik turystyczny") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "cities") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(City.entries) { city ->
                        FilterChip(
                            selected = state.city == city,
                            onClick = { onCitySelect(city) },
                            label = { Text(city.label) }
                        )
                    }
                }
            }
            item(key = "tiles") {
                SectionTiles(selected = state.section, onSelect = onSectionSelect)
            }
            item(key = "info") {
                Text(
                    "Stan danych: grudzień 2026. Ceny i rozkłady sprawdź przed wyjazdem.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!state.isLoading && state.items.isEmpty()) {
                item(key = "empty") {
                    Text(
                        "Niezbędnik dla miasta ${state.city.label} jest jeszcze w przygotowaniu.",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }
            items(state.items, key = { it.id }) { item ->
                GuideCard(
                    item = item,
                    onToggleFavorite = { onToggleFavorite(item) },
                    onCall = onCall,
                    onOpenUrl = onOpenUrl,
                    onShowOnMap = { onShowOnMap(item) },
                    onAddToTrip = { itemToAdd = item }
                )
            }
        }
    }

    itemToAdd?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToAdd = null },
            title = { Text("Dodaj do planu") },
            text = {
                if (state.trips.isEmpty()) {
                    Text("Nie masz jeszcze planów. Utwórz plan w zakładce Plany.")
                } else {
                    Column {
                        state.trips.forEach { trip ->
                            TextButton(
                                onClick = {
                                    onAddToTrip(item, trip)
                                    itemToAdd = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("${trip.name} · ${trip.destination}") }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { itemToAdd = null }) { Text("Anuluj") } }
        )
    }
}

@Composable
private fun SectionTiles(selected: GuideSection, onSelect: (GuideSection) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GuideSection.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { section ->
                    val isSelected = section == selected
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(section) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(sectionIcon(section), contentDescription = null, modifier = Modifier.size(28.dp))
                            Text(section.label, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideCard(
    item: GuideItem,
    onToggleFavorite: () -> Unit,
    onCall: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowOnMap: () -> Unit,
    onAddToTrip: () -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    item.category?.let {
                        Text(it.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Usuń z ulubionych" else "Dodaj do ulubionych",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Text(item.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                item.phone?.let { phone ->
                    TextButton(onClick = { onCall(phone) }) {
                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(" Zadzwoń")
                    }
                }
                item.url?.let { url -> TextButton(onClick = { onOpenUrl(url) }) { Text("Strona") } }
                if (item.lat != null && item.lng != null) {
                    TextButton(onClick = onShowOnMap) { Text("Mapa") }
                    TextButton(onClick = onAddToTrip) { Text("Do planu") }
                }
            }
        }
    }
}

private fun sectionIcon(section: GuideSection): ImageVector = when (section) {
    GuideSection.ATRAKCJE -> Icons.Default.Star
    GuideSection.TRANSPORT -> Icons.Default.LocationOn
    GuideSection.INFORMACJA -> Icons.Default.Info
    GuideSection.ALARMOWE -> Icons.Default.Warning
}

private fun Context.openIntent(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, "Brak aplikacji do otwarcia tej akcji", Toast.LENGTH_SHORT).show()
    }
}
