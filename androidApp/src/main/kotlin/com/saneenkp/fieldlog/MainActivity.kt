package com.saneenkp.fieldlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.saneenkp.fieldlog.ui.VisitLedgerRoot
import com.saneenkp.fieldlog.ui.VisitViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val model by viewModels<VisitViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { model.watchToday() }
        }
        setContent { VisitLedgerRoot(model) }
    }
}
