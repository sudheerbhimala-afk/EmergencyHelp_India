package com.example.emergencyhelp_india.data.model

import androidx.annotation.DrawableRes

data class FirstAidGuide(
    val id: String,
    val title: String,
    val hindiTitle: String,
    val emergencyNumber: String = "108",
    val summary: String,
    val steps: List<String>,
    val dos: List<String>,
    val donts: List<String>,
    @param:DrawableRes val iconRes: Int,
    val videoUrl: String? = null,
    val videoTitle: String? = null
)
