package com.saneenkp.fieldlog.photo

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File

@Composable
internal fun rememberCameraLauncher(
    prepare: () -> File,
    onResult: (Boolean) -> Unit,
    onFailure: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val camera = rememberLauncherForActivityResult(TakePicture(), onResult)
    return {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.photos", prepare())
            camera.launch(uri)
        } catch (_: ActivityNotFoundException) {
            onFailure("No camera app available. You can save without a photo.")
        } catch (_: SecurityException) {
            onFailure("Camera access blocked. You can save without a photo.")
        }
    }
}
