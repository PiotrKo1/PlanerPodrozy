package com.example.planerpodryzaliczenie.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.planerpodryzaliczenie.ui.guide.GuideScreen
import com.example.planerpodryzaliczenie.ui.map.TripMapScreen
import com.example.planerpodryzaliczenie.ui.places.AttractionPickerScreen
import com.example.planerpodryzaliczenie.ui.places.PlaceEditScreen
import com.example.planerpodryzaliczenie.ui.settings.SettingsScreen
import com.example.planerpodryzaliczenie.ui.trips.TripDetailScreen
import com.example.planerpodryzaliczenie.ui.trips.TripEditScreen
import com.example.planerpodryzaliczenie.ui.trips.TripListScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = TripListRoute) {
        composable<TripListRoute> {
            TripListScreen(
                onTripClick = { id -> navController.navigate(TripDetailRoute(id)) },
                onAddTrip = { navController.navigate(TripEditRoute()) }
            )
        }
        composable<TripDetailRoute> {
            TripDetailScreen(
                onEditTrip = { id -> navController.navigate(TripEditRoute(id)) },
                onAddPlace = { id -> navController.navigate(AttractionPickerRoute(id)) },
                onEditPlace = { tripId, placeId -> navController.navigate(PlaceEditRoute(tripId, placeId)) },
                onOpenMap = { id -> navController.navigate(TripMapRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<TripEditRoute> {
            TripEditScreen(onDone = { navController.popBackStack() })
        }
        composable<AttractionPickerRoute> {
            AttractionPickerScreen(
                onPickOnMap = { id -> navController.navigate(TripMapRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<PlaceEditRoute> {
            PlaceEditScreen(onDone = { navController.popBackStack() })
        }
        composable<TripMapRoute> {
            TripMapScreen(
                onAddPlaceAt = { tripId, day, latLng ->
                    navController.navigate(
                        PlaceEditRoute(
                            tripId = tripId,
                            lat = latLng.latitude.toString(),
                            lng = latLng.longitude.toString(),
                            day = day
                        )
                    )
                },
                onEditPlace = { tripId, placeId -> navController.navigate(PlaceEditRoute(tripId, placeId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable<GuideRoute> {
            GuideScreen()
        }
        composable<SettingsRoute> {
            SettingsScreen()
        }
    }
}
