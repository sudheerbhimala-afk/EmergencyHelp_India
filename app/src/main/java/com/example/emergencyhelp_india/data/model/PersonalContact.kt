package com.example.emergencyhelp_india.data.model

data class PersonalContact(
    val id: String = System.currentTimeMillis().toString(),
    val name: String,
    val phone: String,
    val relation: String = "Family",
    val notes: String = ""
)
