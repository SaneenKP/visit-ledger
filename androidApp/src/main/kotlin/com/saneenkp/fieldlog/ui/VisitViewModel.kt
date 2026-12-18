package com.saneenkp.fieldlog.ui

import android.app.Application
import android.database.SQLException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.saneenkp.fieldlog.VisitLedgerApp
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.photo.DraftPhoto
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update

class VisitViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    private val visits = (app as VisitLedgerApp).visits
    private val draftPhoto = DraftPhoto(app.filesDir, saved)
    private val state = MutableStateFlow(VisitUiState())

    val uiState = state.asStateFlow()
    val editing = saved.getStateFlow("editing", false)
    val photo = draftPhoto.path
    val online = visits.online

    init {
        viewModelScope.launch { visits.recoverPendingVisits() }
    }

    suspend fun watchToday() = coroutineScope {
        launch {
            visits.changes.collectLatest {
                try {
                    val day = visits.today()
                    state.update { it.copy(day = day, readError = false) }
                } catch (_: SQLException) {
                    state.update { it.copy(readError = true) }
                }
            }
        }
        visits.refreshConnection()
        while (isActive) {
            delay(60_000)
            refresh()
        }
    }

    fun refresh() = visits.refresh()

    fun start() {
        state.update { it.copy(formError = null) }
        saved["editing"] = true
    }

    fun discard() {
        removePhoto()
        saved["editing"] = false
    }

    fun removePhoto() = draftPhoto.discard()

    fun preparePhoto() = draftPhoto.prepare()

    fun captured(success: Boolean) {
        val attached = draftPhoto.finish(success)
        if (success) {
            val error = if (attached) null else "Couldn’t read the photo. Try again."
            state.update { it.copy(formError = error) }
        }
    }

    fun cameraFailed(message: String) {
        draftPhoto.finish(false)
        state.update { it.copy(formError = message) }
    }

    fun save(shop: String, outcome: Outcome, note: String) {
        if (state.value.saving || !editing.value) return
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                visits.save(shop, outcome, note, photo.value)
                draftPhoto.clearReference()
                saved["editing"] = false
            } catch (_: SQLException) {
                state.update { it.copy(formError = "Couldn’t save. Check available storage and try again.") }
            } finally {
                state.update { it.copy(saving = false) }
            }
        }
    }
}
