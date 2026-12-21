package com.example.emergencyhelp_india.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.emergencyhelp_india.R

enum class HelplineCategory(@param:StringRes val labelRes: Int, val displayName: String) {
    ALL(R.string.cat_all, "All Services"),
    POLICE(R.string.cat_police, "Police & Security"),
    MEDICAL(R.string.cat_medical, "Medical & Health"),
    DISASTER(R.string.cat_disaster, "Fire & Disaster"),
    WOMEN_CHILD(R.string.cat_women_child, "Women & Child"),
    TRAVEL(R.string.cat_travel, "Highways & Rails"),
    CYBER(R.string.cat_cyber, "Cyber & Banking"),
    UTILITIES(R.string.cat_utilities, "Utilities & Civic"),
    WILDLIFE(R.string.cat_wildlife, "Forest & Wildlife")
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
