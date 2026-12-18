package com.saneenkp.fieldlog.model

data class Visit(
    val id: String,
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long,
    val synced: Boolean = false,
    val photo: String? = null
)
