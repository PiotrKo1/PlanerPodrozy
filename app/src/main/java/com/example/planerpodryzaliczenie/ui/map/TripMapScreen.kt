package com.example.planerpodryzaliczenie.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.example.planerpodryzaliczenie.domain.model.GeoPoint
import com.example.planerpodryzaliczenie.domain.model.Place
import com.example.planerpodryzaliczenie.domain.model.PlaceCategory
import com.example.planerpodryzaliczenie.domain.model.RouteProfile
import com.example.planerpodryzaliczenie.domain.util.Geo
import com.example.planerpodryzaliczenie.ui.components.categoryColor
import com.example.planerpodryzaliczenie.ui.components.emoji
import com.example.planerpodryzaliczenie.ui.components.formatDayHeader
import com.example.planerpodryzaliczenie.ui.components.formatDuration
import com.example.planerpodryzaliczenie.ui.components.formatKm
import kotlinx.coroutines.launch

@Composable
fun TripMapScreen(
    onAddPlaceAt: (Long, Int, LatLng) -> Unit,
    onEditPlace: (Long, Long) -> Unit,
    onBack: () -> Unit,
    viewModel: TripMapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result -> viewModel.onPermissionResult(result.values.any { it }) }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.onPermissionResult(granted)
    }

    TripMapContent(
        state = state,
        onDayChange = viewModel::onDayChange,
        onProfileChange = viewModel::onProfileChange,
        onComputeRoute = viewModel::computeRoute,
        onMapLongClick = { latLng -> onAddPlaceAt(viewModel.tripId, state.selectedDay, latLng) },
        onPlaceInfoClick = { place -> onEditPlace(viewModel.tripId, place.id) },
        onLocationClick = {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        },
        onBack = onBack
    )
}

private val SheetPeekHeight = 210.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripMapContent(
    state: TripMapUiState,
    onDayChange: (Int) -> Unit,
    onProfileChange: (RouteProfile) -> Unit,
    onComputeRoute: () -> Unit,
    onMapLongClick: (LatLng) -> Unit,
    onPlaceInfoClick: (Place) -> Unit,
    onLocationClick: () -> Unit,
    onBack: () -> Unit
) {
    val scaffoldState = rememberBottomSheetScaffoldState()
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(state.city.lat, state.city.lng), 13f)
    }
    val scope = rememberCoroutineScope()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = SheetPeekHeight,
        sheetContent = {
            MapSheet(
                state = state,
                onDayChange = onDayChange,
                onProfileChange = onProfileChange,
                onComputeRoute = onComputeRoute,
                onPlaceFocus = { place ->
                    scope.launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(LatLng(place.lat, place.lng), 16f)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                TripMap(
                    state = state,
                    cameraPositionState = cameraPositionState,
                    onMapLongClick = onMapLongClick,
                    onPlaceInfoClick = onPlaceInfoClick,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    FloatingCircle {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wróć")
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(shape = CircleShape, shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
                        Text(
                            if (state.tripName.isBlank()) "Mapa planu" else state.tripName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
                if (!state.hasLocationPermission) {
                    Spacer(Modifier.width(10.dp))
                    FloatingCircle {
                        IconButton(onClick = onLocationClick) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Pokaż moją lokalizację")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCircle(content: @Composable () -> Unit) {
    Surface(
        shape = CircleShape,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        content()
    }
}

@Composable
private fun TripMap(
    state: TripMapUiState,
    cameraPositionState: CameraPositionState,
    onMapLongClick: (LatLng) -> Unit,
    onPlaceInfoClick: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    var mapLoaded by remember { mutableStateOf(false) }
    val points = state.places.map { LatLng(it.lat, it.lng) }
    val routeColor = MaterialTheme.colorScheme.primary

    LaunchedEffect(state.city) {
        if (points.isEmpty()) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(LatLng(state.city.lat, state.city.lng), 13f)
        }
    }

    LaunchedEffect(mapLoaded, points) {
        if (!mapLoaded || points.isEmpty()) return@LaunchedEffect
        val update = if (points.size == 1) {
            CameraUpdateFactory.newLatLngZoom(points.first(), 15f)
        } else {
            val bounds = LatLngBounds.builder().apply { points.forEach { include(it) } }.build()
            CameraUpdateFactory.newLatLngBounds(bounds, 140)
        }
        cameraPositionState.animate(update)
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        contentPadding = PaddingValues(top = 72.dp, bottom = SheetPeekHeight),
        properties = MapProperties(isMyLocationEnabled = state.hasLocationPermission),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = true,
            myLocationButtonEnabled = state.hasLocationPermission,
            mapToolbarEnabled = false
        ),
        onMapLoaded = { mapLoaded = true },
        onMapLongClick = onMapLongClick
    ) {
        state.places.forEachIndexed { index, place ->
            Marker(
                state = rememberMarkerState(key = "place-${place.id}", position = LatLng(place.lat, place.lng)),
                title = "${index + 1}. ${place.name}",
                snippet = "${place.category.label} · dotknij, aby edytować",
                icon = BitmapDescriptorFactory.defaultMarker(markerHue(place.category)),
                onInfoWindowClick = { onPlaceInfoClick(place) }
            )
        }
        val route = state.route
        if (route != null && route.points.size >= 2) {
            Polyline(points = route.points.map { LatLng(it.lat, it.lng) }, color = routeColor, width = 12f)
        } else if (points.size >= 2) {
            Polyline(points = points, color = routeColor, width = 6f, pattern = listOf(Dash(30f), Gap(20f)))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapSheet(
    state: TripMapUiState,
    onDayChange: (Int) -> Unit,
    onProfileChange: (RouteProfile) -> Unit,
    onComputeRoute: () -> Unit,
    onPlaceFocus: (Place) -> Unit
) {
    val meters = Geo.pathLengthMeters(state.places.map { GeoPoint(it.lat, it.lng) })
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                formatDayHeader(state.selectedDay, state.startDate),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val route = state.route
            if (route != null) {
                Text(
                    "${formatKm(route.distanceMeters)} · ${formatDuration(route.durationSeconds)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Trasa ${state.profile.verb}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    if (state.places.isEmpty()) "Brak miejsc na ten dzień"
                    else "${state.places.size} miejsc · ok. ${formatKm(meters)}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    if (state.places.isEmpty()) "Przytrzymaj palec na mapie, aby dodać miejsce"
                    else "Odległość w linii prostej",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.routeNote?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        Button(
            onClick = onComputeRoute,
            enabled = !state.isLoadingRoute && state.places.size >= 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(if (state.isLoadingRoute) "Wyznaczam trasę…" else "Wyznacz trasę")
        }
        if (state.maxDay > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..state.maxDay).toList()) { day ->
                    FilterChip(
                        selected = day == state.selectedDay,
                        onClick = { onDayChange(day) },
                        label = { Text("Dzień $day") }
                    )
                }
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            RouteProfile.entries.forEachIndexed { index, profile ->
                SegmentedButton(
                    selected = state.profile == profile,
                    onClick = { onProfileChange(profile) },
                    shape = SegmentedButtonDefaults.itemShape(index, RouteProfile.entries.size)
                ) { Text(profile.label) }
            }
        }
        if (state.places.isNotEmpty()) {
            Text("Przystanki", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(state.places, key = { _, place -> place.id }) { index, place ->
                    StopCard(number = index + 1, place = place, onClick = { onPlaceFocus(place) })
                }
            }
        }
        Text(
            "Przytrzymaj palec na mapie, aby dodać własne miejsce. Dotknij dymka pinezki, aby je edytować.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StopCard(number: Int, place: Place, onClick: () -> Unit) {
    val color = categoryColor(place.category)
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.width(168.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = color, modifier = Modifier.size(26.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$number", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(place.category.emoji, modifier = Modifier.clearAndSetSemantics { })
            }
            Text(
                place.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                place.category.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun markerHue(category: PlaceCategory): Float = when (category) {
    PlaceCategory.ZABYTEK -> BitmapDescriptorFactory.HUE_AZURE
    PlaceCategory.MUZEUM -> BitmapDescriptorFactory.HUE_VIOLET
    PlaceCategory.PARK -> BitmapDescriptorFactory.HUE_GREEN
    PlaceCategory.JEDZENIE -> BitmapDescriptorFactory.HUE_ORANGE
    PlaceCategory.NOCLEG -> BitmapDescriptorFactory.HUE_ROSE
    PlaceCategory.TRANSPORT -> BitmapDescriptorFactory.HUE_YELLOW
    PlaceCategory.INNE -> BitmapDescriptorFactory.HUE_RED
}
