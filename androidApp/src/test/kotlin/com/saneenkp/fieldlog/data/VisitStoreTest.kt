package com.saneenkp.fieldlog.data

import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.Visit
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class VisitStoreTest {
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
}
