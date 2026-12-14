package com.example.planerpodryzaliczenie.ui.trips

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.planerpodryzaliczenie.ui.theme.PlanerPodróżyZaliczenieTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TripEditContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setForm(state: TripFormState, onName: (String) -> Unit = {}, onSave: () -> Unit = {}) {
        composeRule.setContent {
            PlanerPodróżyZaliczenieTheme {
                TripEditContent(
                    state = state,
                    onNameChange = onName,
                    onDestinationChange = {},
                    onDatesChange = { _, _ -> },
                    onSave = onSave,
                    onMessageShown = {},
                    onBack = {}
                )
            }
        }
    }

    @Test
    fun pokazujeBladNazwyZeStanu() {
        setForm(TripFormState(nameError = "Podaj nazwę planu"))
        composeRule.onNodeWithText("Podaj nazwę planu").assertIsDisplayed()
    }

    @Test
    fun wpisanyTekstTrafiaDoCallbacku() {
        var typed = ""
        setForm(TripFormState(), onName = { typed = it })
        composeRule.onNodeWithTag("tripName").performTextInput("Wrocław")
        assertEquals("Wrocław", typed)
    }

    @Test
    fun klikniecieZapiszWywolujeZapis() {
        var saved = false
        setForm(TripFormState(name = "Weekend"), onSave = { saved = true })
        composeRule.onNodeWithText("Zapisz").performClick()
        assertTrue(saved)
    }
}
