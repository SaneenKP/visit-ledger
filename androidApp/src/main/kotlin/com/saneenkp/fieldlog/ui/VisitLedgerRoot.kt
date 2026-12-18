package com.saneenkp.fieldlog.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saneenkp.fieldlog.photo.rememberCameraLauncher
import com.saneenkp.fieldlog.ui.form.VisitFormScreen
import com.saneenkp.fieldlog.ui.theme.VisitLedgerTheme
import com.saneenkp.fieldlog.ui.today.TodayScreen
import java.util.Date

@Composable
internal fun VisitLedgerRoot(model: VisitViewModel) {
    val editing by model.editing.collectAsStateWithLifecycle()
    val state by model.uiState.collectAsStateWithLifecycle()
    val capture = rememberCameraLauncher(model::preparePhoto, model::captured, model::cameraFailed)

    VisitLedgerTheme {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = 600.dp)) {
                    if (editing) {
                        FormRoute(model, state, capture)
                    } else {
                        TodayRoute(model, state)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormRoute(model: VisitViewModel, state: VisitUiState, capture: () -> Unit) {
    val photo by model.photo.collectAsStateWithLifecycle()
    VisitFormScreen(
        saving = state.saving,
        error = state.formError,
        photo = photo,
        capture = capture,
        remove = model::removePhoto,
        preview = { ShopfrontPhoto(it, Modifier.fillMaxWidth().height(180.dp)) },
        backHandler = { BackHandler(onBack = it) },
        close = model::discard,
        save = model::save
    )
}

@Composable
private fun TodayRoute(model: VisitViewModel, state: VisitUiState) {
    val connected by model.online.collectAsStateWithLifecycle()
    val context = LocalContext.current
    TodayScreen(
        day = state.day,
        online = connected,
        readError = state.readError,
        time = { DateFormat.getTimeFormat(context).format(Date(it)) },
        onAdd = model::start,
        reload = model::refresh,
        thumbnail = { ShopfrontPhoto(it, Modifier.size(64.dp)) }
    )
}
