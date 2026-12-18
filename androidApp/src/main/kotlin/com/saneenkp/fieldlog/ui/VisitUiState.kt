package com.saneenkp.fieldlog.ui

import com.saneenkp.fieldlog.model.Day

data class VisitUiState(
    val day: Day? = null,
    val readError: Boolean = false,
    val saving: Boolean = false,
    val formError: String? = null
)
