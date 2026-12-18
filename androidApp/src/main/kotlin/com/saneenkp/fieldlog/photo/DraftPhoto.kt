package com.saneenkp.fieldlog.photo

import androidx.lifecycle.SavedStateHandle
import java.io.File
import java.util.UUID

class DraftPhoto(private val directory: File, private val state: SavedStateHandle) {
    val path = state.getStateFlow<String?>("photo", null)

    fun prepare(): File {
        val file = File(directory, "photos/${UUID.randomUUID()}.jpg")
        file.parentFile?.mkdirs()
        state["capture"] = file.absolutePath
        return file
    }

    fun finish(success: Boolean): Boolean {
        val file = File(state.remove<String>("capture") ?: return false)
        if (success && file.length() > 0) {
            state["photo"] = file.absolutePath
            return true
        }
        file.delete()
        return false
    }

    fun discard() {
        path.value?.let { File(it).delete() }
        clearReference()
    }

    // A saved visit owns its photo. Closing the form must leave the file intact.
    fun clearReference() {
        state["photo"] = null
    }
}
