package com.example.emergencyhelp_india

import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.emergencyhelp_india.data.repository.AppStatePreferences
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration

class EmergencyHelpApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // 1. Install global crash guard for AdMob and background threads
        installCrashGuard()

        // 2. Enforce Dark Theme only (V3) & saved app language
        try {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            val savedLang = AppStatePreferences(this).getSelectedLanguage()
            if (savedLang.isNotBlank()) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(savedLang))
            }
        } catch (t: Throwable) {
            Log.e("EmergencyHelpApp", "Theme/Locale initialization error", t)
        }

        // 3. Initialize Google Mobile Ads SDK on main thread per official Google guidelines
        try {
            val testConfig = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                .build()
            MobileAds.setRequestConfiguration(testConfig)

            MobileAds.initialize(this) { status ->
                Log.d("EmergencyHelpApp", "MobileAds initialized: ${status.adapterStatusMap.keys}")
            }
        } catch (t: Throwable) {
            Log.e("EmergencyHelpApp", "Safe catch during MobileAds initialization", t)
        }
    }

    private fun installCrashGuard() {
        val originalHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val trace = Log.getStackTraceString(throwable)
            Log.e("EmergencyHelpApp", "Uncaught exception intercepted on thread: ${thread.name}", throwable)

            // If the crash originates from AdMob / Google Play Services ads, catch and suppress it
            val isAdMobCrash = trace.contains("com.google.android.gms.ads") ||
                    trace.contains("MobileAds") ||
                    trace.contains("admob") ||
                    trace.contains("adservices")

            if (isAdMobCrash) {
                Log.w("EmergencyHelpApp", "AdMob crash safely suppressed to keep app running smoothly")
                return@setDefaultUncaughtExceptionHandler
            }

            originalHandler?.uncaughtException(thread, throwable)
        }
    }
}
