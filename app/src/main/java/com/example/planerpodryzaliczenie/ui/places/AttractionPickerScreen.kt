package com.example.planerpodryzaliczenie.ui.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.ui.components.formatDayHeader
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import com.example.planerpodryzaliczenie.ui.components.EmojiBadge
import com.example.planerpodryzaliczenie.ui.components.EmptyState
import com.example.planerpodryzaliczenie.ui.components.categoryColor
import com.example.planerpodryzaliczenie.ui.components.emoji

@Composable
fun AttractionPickerScreen(
    onPickOnMap: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: AttractionPickerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }
    AttractionPickerContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onAdd = viewModel::addAttraction,
        onPickOnMap = { onPickOnMap(viewModel.tripId) },
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttractionPickerContent(
    state: AttractionPickerUiState,
    snackbarHostState: SnackbarHostState,
    onAdd: (GuideItem, Int) -> Unit,
    onPickOnMap: () -> Unit,
    onBack: () -> Unit
) {
    var categoryFilter by rememberSaveable { mutableStateOf<PlaceCategory?>(null) }
    var itemForDayChoice by remember { mutableStateOf<GuideItem?>(null) }
    val categories = state.attractions.mapNotNull { it.category }.distinct()
    val visible = state.attractions.filter { categoryFilter == null || it.category == categoryFilter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.city.isBlank()) "Atrakcje" else "Atrakcje: ${state.city}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "own") {
                OutlinedButton(onClick = onPickOnMap, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Place, contentDescription = null)
                    Text("Własne miejsce – wybierz na mapie", modifier = Modifier.padding(start = 8.dp))
                }
            }
            if (state.attractions.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        emoji = "🧳",
                        title = "Katalog w przygotowaniu",
                        message = "Dla miasta ${state.city} nie ma jeszcze gotowych atrakcji. Wybierz własne miejsce na mapie przyciskiem powyżej."
                    )
                }
            } else {
                item(key = "filters") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = categoryFilter == null,
                                onClick = { categoryFilter = null },
                                label = { Text("Wszystkie") }
                            )
                        }
                        items(categories) { category ->
                            FilterChip(
                                selected = categoryFilter == category,
                                onClick = { categoryFilter = category },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }
                items(visible, key = { it.id }) { item ->
                    AttractionCard(
                        item = item,
                        isAdded = item.id in state.addedIds,
                        onAdd = {
                            if (state.maxDay == 1) onAdd(item, 1) else itemForDayChoice = item
                        }
                    )
                }
            }
        }
    }

    itemForDayChoice?.let { item ->
        AlertDialog(
            onDismissRequest = { itemForDayChoice = null },
            title = { Text("Który dzień?") },
            text = {
                Column {
                    (1..state.maxDay).forEach { day ->
                        TextButton(
                            onClick = {
                                onAdd(item, day)
                                itemForDayChoice = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(formatDayHeader(day, state.startDate)) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { itemForDayChoice = null }) { Text("Anuluj") }
            }
        )
    }
}

@Composable
private fun AttractionCard(item: GuideItem, isAdded: Boolean, onAdd: () -> Unit) {
    val category = item.category ?: PlaceCategory.INNE
    val color = categoryColor(category)
    ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(emoji = category.emoji, background = color.copy(alpha = 0.15f))
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(category.label, style = MaterialTheme.typography.labelMedium, color = color)
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                }
            }
            Text(
                item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (isAdded) {
                    FilledTonalButton(onClick = onAdd) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Text("W planie – dodaj ponownie", modifier = Modifier.padding(start = 6.dp))
                    }
                } else {
                    Button(onClick = onAdd) { Text("Dodaj do planu") }
                }
            }
        }
    }
}
