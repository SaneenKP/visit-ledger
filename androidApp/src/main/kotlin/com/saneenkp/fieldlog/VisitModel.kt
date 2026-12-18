package com.saneenkp.fieldlog

import android.app.Application
import android.database.SQLException
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import java.io.File
import java.util.UUID

class VisitLedgerApp : Application() {
    val network by lazy { NetworkMonitor(this) }
    val store by lazy { VisitStore(this) }
}

class VisitModel(private val app: Application, private val state: SavedStateHandle) : AndroidViewModel(app) {
    private val ledger = app as VisitLedgerApp
    private val store = ledger.store
    var day by mutableStateOf<Day?>(null)
        private set
    var readError by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var saving by mutableStateOf(false)
        private set
    val editing = state.getStateFlow("editing", false)
    val photo = state.getStateFlow<String?>("photo", null)

    init {
        // Observe for the lifetime of this model, including while a camera or
        // system settings screen covers the activity.
        viewModelScope.launch(Dispatchers.IO) {
            ledger.network.online.collect { online ->
                try {
                    store.pendingIds().forEach { app.schedule(it, retryNow = online) }
                } catch (_: SQLException) {
                    // The screen's storage observer reports the read failure.
                }
            }
        }
    }

    fun retrySync(id: String): Boolean {
        val online = ledger.network.refresh()
        app.schedule(id, retryNow = true)
        return online
    }

    suspend fun watch() = coroutineScope {
        launch {
            store.changes.collectLatest {
                try {
                    day = withContext(Dispatchers.IO) { store.today() }
                    readError = false
                } catch (_: SQLException) {
                    readError = true
                }
            }
        }
        ledger.network.refresh()
        while (isActive) {
            delay(60_000)
            refresh()
        }
    }

    fun refresh() { store.changes.value++ }

    fun start() {
        error = null
        state["editing"] = true
    }

    fun discard() {
        removePhoto()
        state["editing"] = false
    }

    fun removePhoto() {
        photo.value?.let { File(it).delete() }
        state["photo"] = null
    }

    fun newPhoto(): File {
        val file = File(app.filesDir, "photos/${UUID.randomUUID()}.jpg")
        file.parentFile?.mkdirs()
        state["capture"] = file.absolutePath
        return file
    }

    fun captured(success: Boolean) {
        val file = File(state.remove<String>("capture") ?: return)
        if (success && file.length() > 0) {
            state["photo"] = file.absolutePath
            error = null
        } else {
            file.delete()
            if (success) error = "Couldn’t read the photo. Try again."
        }
    }

    fun save(shop: String, outcome: Outcome, note: String) {
        if (saving || !editing.value) return
        saving = true
        val visit = Visit(UUID.randomUUID().toString(), shop, outcome, note,
            System.currentTimeMillis(), photo = photo.value)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { store.save(visit) }
                state["photo"] = null
                state["editing"] = false
                app.schedule(visit.id)
            } catch (_: SQLException) {
                error = "Couldn’t save. Check available storage and try again."
            } finally {
                saving = false
            }
        }
    }
}
