package com.saneenkp.fieldlog.sync

import com.saneenkp.fieldlog.data.VisitStore
import com.saneenkp.fieldlog.model.Visit
import java.io.IOException

suspend fun syncVisit(store: VisitStore, id: String, send: suspend (Visit) -> String): Boolean {
    val visit = store.pending(id) ?: return true
    val receipt = try {
        send(visit)
    } catch (_: IOException) {
        return false
    }
    if (receipt != id) return false
    store.acknowledge(id)
    return true
}
