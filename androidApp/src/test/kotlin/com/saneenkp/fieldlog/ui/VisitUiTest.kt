package com.saneenkp.fieldlog.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.saneenkp.fieldlog.model.Day
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.Visit
import com.saneenkp.fieldlog.ui.form.VisitFormScreen
import com.saneenkp.fieldlog.ui.theme.VisitLedgerTheme
import com.saneenkp.fieldlog.ui.today.TodayScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h852dp-night-420dpi")
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class VisitUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun newVisitReturnsToTopButSyncKeepsPosition() {
        fun visit(id: Int) = Visit("$id", "Shop $id", Outcome.ORDER, "", id.toLong())
        val rows = mutableStateOf((20 downTo 1).map(::visit))
        compose.setContent {
            VisitLedgerTheme {
                TodayScreen(
                    day = Day("Monday", rows.value, rows.value.count { !it.synced }),
                    online = true,
                    readError = false,
                    time = { "12:00" },
                    onAdd = {},
                    reload = {},
                    thumbnail = {}
                )
            }
        }
        compose.onAllNodesWithText("Pending")[0].assertIsDisplayed()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(10)
        compose.runOnIdle { rows.value = rows.value.map { it.copy(synced = true) } }
        compose.onNodeWithText("Pending").assertDoesNotExist()
        compose.onNodeWithText("Shop 10").assertIsDisplayed()
        compose.onNodeWithText("Shop 20").assertIsNotDisplayed()
        compose.runOnIdle { rows.value = listOf(visit(21)) + rows.value }
        compose.onNodeWithText("Shop 21").assertIsDisplayed()
    }

    @Test fun saveRequiresShopAndOutcome() {
        var saved = ""
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            VisitLedgerTheme {
                VisitFormScreen(
                    saving = false,
                    error = null,
                    photo = null,
                    capture = {},
                    remove = {},
                    preview = {},
                    backHandler = {},
                    close = {}
                ) { shop, outcome, _ ->
                    saved = "$shop: $outcome"
                }
            }
        }
        val save = compose.onNodeWithText("Save visit")
        save.assertIsNotEnabled()
        compose.onNode(hasSetTextAction() and hasText("Shop name")).performTextInput("Iris Books")
        save.assertIsNotEnabled()
        compose.onNodeWithText("Order placed").performClick()
        restoration.emulateSavedInstanceStateRestore()
        save.performClick()
        assertEquals("Iris Books: ORDER", saved)
    }
}
