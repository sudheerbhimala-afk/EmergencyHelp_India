package com.example.emergencyhelp_india.data.repository

import android.content.Context
import android.content.SharedPreferences

class AppStatePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(completed: Boolean = true) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }

    fun getLastSelectedTab(): Int {
        return prefs.getInt(KEY_LAST_TAB, 0)
    }

    fun setLastSelectedTab(tabIndex: Int) {
        prefs.edit().putInt(KEY_LAST_TAB, tabIndex).apply()
    }

    fun getLastDirectoryScope(): Int {
        return prefs.getInt(KEY_LAST_DIRECTORY_SCOPE, 0)
    }

    fun setLastDirectoryScope(scopeIndex: Int) {
        prefs.edit().putInt(KEY_LAST_DIRECTORY_SCOPE, scopeIndex).apply()
    }

    fun getSelectedLanguage(): String {
        return prefs.getString(KEY_SELECTED_LANGUAGE, "en") ?: "en"
    }

    fun setSelectedLanguage(languageTag: String) {
        prefs.edit().putString(KEY_SELECTED_LANGUAGE, languageTag).apply()
    }

    companion object {
        private const val PREFS_NAME = "emergency_app_state_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "key_onboarding_completed"
        private const val KEY_LAST_TAB = "key_last_selected_tab"
        private const val KEY_LAST_DIRECTORY_SCOPE = "key_last_directory_scope"
        private const val KEY_SELECTED_LANGUAGE = "key_selected_language"
    }
}
