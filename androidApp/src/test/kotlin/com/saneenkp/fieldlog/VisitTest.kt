package com.saneenkp.fieldlog

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VisitTest {
    private val visit = Visit("shop-1", "Iris Books", Outcome.ORDER, "Two cases", System.currentTimeMillis())

    @Test fun visitSurvivesReopenAndYesterdayIsExcluded() {
        val context = RuntimeEnvironment.getApplication()
        VisitStore(context).use {
            it.save(visit)
            it.save(visit.copy(id = "older", createdAt = 0))
        }
        VisitStore(context).use {
            assertEquals(listOf(visit), it.today().visits)
            assertEquals(2, it.today().pending)
        }
    }

    @Test fun failedSendStaysPendingUntilAcknowledged() = runBlocking {
        VisitStore(RuntimeEnvironment.getApplication()).use { store ->
            store.save(visit)
            assertFalse(sync(store, visit.id) { throw IOException() })
            assertEquals(visit, store.pending(visit.id))
            assertTrue(sync(store, visit.id) { it.id })
            assertTrue(store.today().visits.single().synced)
            assertTrue(sync(store, visit.id) { error("Already synced") })
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h852dp-night-420dpi")
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class FormTest {
    @get:Rule val compose = createComposeRule()

    @Test fun saveRequiresShopAndOutcome() {
        var saved = ""
        compose.setContent {
            VisitLedgerTheme {
                VisitForm(false, null, null, {}, {}, {}, {}, {}) { shop, outcome, _ ->
                    saved = "$shop: $outcome"
                }
            }
        }
        val save = compose.onNodeWithText("Save visit")
        save.assertIsNotEnabled()
        compose.onNode(hasSetTextAction() and hasText("Shop name")).performTextInput("Iris Books")
        save.assertIsNotEnabled()
        compose.onNodeWithText("Order placed").performClick()
        save.performClick()
        assertEquals("Iris Books: ORDER", saved)
    }
}
