package com.saneenkp.fieldlog

import android.net.NetworkCapabilities
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VisitTest {
    private val visit = Visit("shop-1", "Iris Books", Outcome.ORDER, "Two cases", System.currentTimeMillis())

    @Test fun mobileDataCanSendEvenWhenCarrierValidationIsMissing() {
        for (transport in listOf(NetworkCapabilities.TRANSPORT_CELLULAR, NetworkCapabilities.TRANSPORT_WIFI)) {
            val network = ShadowNetworkCapabilities.newInstance()
            shadowOf(network).addTransportType(transport)
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
            assertFalse(network.usable())
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            assertEquals(transport == NetworkCapabilities.TRANSPORT_CELLULAR, network.usable())
            shadowOf(network).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            assertTrue(network.usable())
            shadowOf(network).removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
            assertFalse(network.usable())
        }
    }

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
class VisitUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun newVisitReturnsToTopButSyncKeepsPosition() {
        fun visit(id: Int) = Visit("$id", "Shop $id", Outcome.ORDER, "", id.toLong())
        var retried = ""
        val rows = mutableStateOf((20 downTo 1).map(::visit))
        compose.setContent {
            VisitLedgerTheme {
                Today(Day("Monday", rows.value, 0), true, false, { "12:00" }, {}, {}, { retried = it }, {})
            }
        }
        compose.onAllNodesWithText("Retry sync")[0].performClick()
        assertEquals("20", retried)
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(10)
        compose.runOnIdle { rows.value = rows.value.map { it.copy(synced = true) } }
        compose.onNodeWithText("Retry sync").assertDoesNotExist()
        compose.onNodeWithText("Shop 10").assertIsDisplayed()
        compose.onNodeWithText("Shop 20").assertIsNotDisplayed()
        compose.runOnIdle { rows.value = listOf(visit(21)) + rows.value }
        compose.onNodeWithText("Shop 21").assertIsDisplayed()
    }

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
