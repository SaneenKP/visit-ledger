package com.saneenkp.fieldlog.sync

import com.saneenkp.fieldlog.data.VisitStore
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.Visit
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VisitSyncTest {
    private val visit = Visit("shop-1", "Iris Books", Outcome.ORDER, "Two cases", System.currentTimeMillis())

    @Test fun failedSendStaysPendingUntilAcknowledged() = runBlocking {
        VisitStore(RuntimeEnvironment.getApplication()).use { store ->
            store.save(visit)
            assertFalse(syncVisit(store, visit.id) { throw IOException() })
            assertEquals(visit, store.pending(visit.id))
            assertTrue(syncVisit(store, visit.id) { it.id })
            assertTrue(store.today().visits.single().synced)
            assertTrue(syncVisit(store, visit.id) { error("Already synced") })
        }
    }
}
