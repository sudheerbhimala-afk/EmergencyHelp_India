package com.example.emergencyhelp_india.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.emergencyhelp_india.data.model.EmergencyHelpline
import com.example.emergencyhelp_india.data.model.FirstAidGuide
import java.util.Locale

object LocalizedContentHelper {

    fun getActiveLanguage(): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val tag = if (!appLocales.isEmpty) appLocales[0]?.language else null
        return (tag ?: Locale.getDefault().language).lowercase()
    }

    private fun getOptionalString(context: Context, resName: String): String? {
        val resId = context.resources.getIdentifier(resName, "string", context.packageName)
        if (resId == 0) return null
        val value = context.getString(resId)
        return value.takeIf { it.isNotBlank() }
    }

    fun getHelplineTexts(context: Context, item: EmergencyHelpline): Triple<String, String?, String> {
        val lang = getActiveLanguage()
        return when (lang) {
            "en" -> Triple(item.name, item.hindiName.takeIf { it.isNotBlank() }, item.description)
            "hi" -> {
                val primary = item.hindiName.ifBlank { item.name }
                val secondary = if (item.hindiName.isNotBlank()) item.name else null
                val desc = getOptionalString(context, "helpline_${item.id}_desc") ?: item.description
                Triple(primary, secondary, desc)
            }
            else -> {
                val locName = getOptionalString(context, "helpline_${item.id}_name")
                val locDesc = getOptionalString(context, "helpline_${item.id}_desc") ?: item.description
                if (locName != null && locName != item.name) {
                    Triple(locName, item.name, locDesc)
                } else {
                    Triple(item.name, null, locDesc)
                }
            }
        }
    }

    fun getFirstAidTexts(context: Context, guide: FirstAidGuide): Triple<String, String?, String> {
        val lang = getActiveLanguage()
        return when (lang) {
            "en" -> Triple(guide.title, guide.hindiTitle.takeIf { it.isNotBlank() }, guide.summary)
            "hi" -> {
                val primary = guide.hindiTitle.ifBlank { guide.title }
                val secondary = if (guide.hindiTitle.isNotBlank()) guide.title else null
                val summary = getOptionalString(context, "first_aid_${guide.id}_summary") ?: guide.summary
                Triple(primary, secondary, summary)
            }
            else -> {
                val locTitle = getOptionalString(context, "first_aid_${guide.id}_title")
                val locSummary = getOptionalString(context, "first_aid_${guide.id}_summary") ?: guide.summary
                if (locTitle != null && locTitle != guide.title) {
                    Triple(locTitle, guide.title, locSummary)
                } else {
                    Triple(guide.title, null, locSummary)
                }
            }
        }
    }
}
