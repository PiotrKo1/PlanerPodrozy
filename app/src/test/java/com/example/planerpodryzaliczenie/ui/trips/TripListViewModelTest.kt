package com.example.planerpodryzaliczenie.ui.trips

import app.cash.turbine.test
import com.example.planerpodryzaliczenie.domain.model.Trip
import com.example.planerpodryzaliczenie.testutil.FakeTripRepository
import com.example.planerpodryzaliczenie.testutil.FakeTripShareRepository
import com.example.planerpodryzaliczenie.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TripListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val trip = Trip(1, "Weekend", "Wrocław", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 3))

    @Test
    fun pokazujePlanyZRepozytorium() = runTest {
        val viewModel = TripListViewModel(FakeTripRepository(listOf(trip)), FakeTripShareRepository())
        viewModel.uiState.test {
            var state = awaitItem()
            if (state.isLoading) state = awaitItem()
            assertEquals(listOf(trip), state.trips)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun usunietyPlanZnikaZListy() = runTest {
        val viewModel = TripListViewModel(FakeTripRepository(listOf(trip)), FakeTripShareRepository())
        viewModel.uiState.test {
            var state = awaitItem()
            if (state.isLoading) state = awaitItem()
            viewModel.delete(trip)
            assertTrue(awaitItem().trips.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
