package com.saneenkp.fieldlog.model

data class Day(val date: String, val visits: List<Visit>, val pending: Int)
