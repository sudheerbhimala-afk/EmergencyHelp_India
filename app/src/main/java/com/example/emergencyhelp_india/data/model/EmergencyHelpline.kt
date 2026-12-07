package com.example.emergencyhelp_india.data.model

import androidx.annotation.DrawableRes

enum class HelplineCategory(val displayName: String) {
    ALL("All Services"),
    POLICE("Police & Security"),
    MEDICAL("Medical & Health"),
    DISASTER("Fire & Disaster"),
    WOMEN_CHILD("Women & Child"),
    TRAVEL("Highways & Rails"),
    CYBER("Cyber & Banking"),
    UTILITIES("Utilities & Civic"),
    WILDLIFE("Forest & Wildlife")
}

data class EmergencyHelpline(
    val id: String,
    val name: String,
    val hindiName: String,
    val number: String,
    val alternateContact: String = "",
    val category: HelplineCategory,
    val description: String,
    val nodalMinistry: String = "",
    val operatingHours: String = "24x7",
    val priorityLevel: String = "Critical",
    @param:DrawableRes val iconRes: Int,
    val priority: Int = 0,
    val isNational: Boolean = true,
    val keywords: List<String> = emptyList()
)
