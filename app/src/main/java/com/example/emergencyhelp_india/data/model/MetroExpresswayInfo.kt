package com.example.emergencyhelp_india.data.model

data class MetroExpresswayInfo(
    val name: String,
    val state: String,
    val stdCode: String,
    val deoc: String,
    val police: String,
    val municipal: String,
    val utility: String,
    val expresswayHelp: String,
    val notes: String,
    val isExpressway: Boolean = false
)
