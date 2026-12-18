package com.saneenkp.fieldlog

enum class Outcome(val label: String) {
    ORDER("Order placed"), FOLLOW_UP("Follow-up needed"), NO_ORDER("No order"), CLOSED("Shop closed")
}

data class Visit(
    val id: String,
    val shop: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long,
    val synced: Boolean = false,
    val photo: String? = null
)

data class Day(val date: String, val visits: List<Visit>, val pending: Int)
