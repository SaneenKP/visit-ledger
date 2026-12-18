package com.saneenkp.fieldlog

import android.content.ActivityNotFoundException
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date

class MainActivity : ComponentActivity() {
    private val model by viewModels<VisitModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { model.watch() } }

        setContent {
            val editing by model.editing.collectAsStateWithLifecycle()
            val photo by model.photo.collectAsStateWithLifecycle()
            val camera = rememberLauncherForActivityResult(TakePicture(), model::captured)
            val connected = connectionState()
            VisitLedgerTheme {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
                        Box(Modifier.widthIn(max = 600.dp)) {
                            if (editing) {
                                VisitForm(
                                    model.saving, model.error, photo,
                                    capture = {
                                        try {
                                            camera.launch(FileProvider.getUriForFile(
                                                this@MainActivity, "$packageName.photos", model.newPhoto()))
                                        } catch (_: ActivityNotFoundException) {
                                            model.captured(false)
                                            model.error = "No camera app available. You can save without a photo."
                                        } catch (_: SecurityException) {
                                            model.captured(false)
                                            model.error = "Camera access blocked. You can save without a photo."
                                        }
                                    },
                                    remove = model::removePhoto,
                                    preview = { Photo(it, Modifier.fillMaxWidth().height(180.dp)) },
                                    backHandler = { BackHandler(onBack = it) },
                                    close = model::discard,
                                    save = model::save
                                )
                            } else {
                                Today(model.day, connected, model.readError,
                                    time = { DateFormat.getTimeFormat(this@MainActivity).format(Date(it)) },
                                    onAdd = model::start, retry = model::refresh,
                                    thumbnail = { Photo(it, Modifier.size(64.dp)) })
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun connectionState(): Boolean {
        var connected by remember { mutableStateOf(online()) }
        DisposableEffect(Unit) {
            val manager = getSystemService(ConnectivityManager::class.java)
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                }

                override fun onLost(network: Network) { connected = false }
            }
            manager.registerDefaultNetworkCallback(callback)
            onDispose { manager.unregisterNetworkCallback(callback) }
        }
        return connected
    }
}

@Composable
private fun Photo(path: String, modifier: Modifier) {
    AsyncImage(model = File(path), contentDescription = "Shopfront",
        modifier = modifier.clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
}
