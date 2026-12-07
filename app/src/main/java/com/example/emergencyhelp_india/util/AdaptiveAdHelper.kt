package com.example.emergencyhelp_india.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

object AdaptiveAdHelper {

    private const val TAG = "AdaptiveAdHelper"

    /**
     * Google AdMob Ad Unit IDs:
     * BANNER_AD_UNIT_ID: Production Adaptive Banner
     * TEST_ADAPTIVE_BANNER_AD_UNIT_ID: Google's official sample/test banner unit
     */
    const val BANNER_AD_UNIT_ID = "ca-app-pub-3782279282658975/3521426038"
    const val TEST_ADAPTIVE_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

    data class AdaptiveBannerDimension(
        val widthDp: Int,
        val heightDp: Int
    )

    fun getActivity(context: Context): Activity? {
        var currentContext: Context? = context
        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) {
                return currentContext
            }
            currentContext = currentContext.baseContext
        }
        return null
    }

    /**
     * Calculates Google AdMob Anchored Adaptive Banner dimensions
     * based on current device screen width and density.
     */
    fun getAdaptiveBannerDimension(context: Context): AdaptiveBannerDimension {
        return try {
            val displayMetrics: DisplayMetrics = context.resources.displayMetrics
            val density = if (displayMetrics.density > 0f) displayMetrics.density else 1f
            val widthPixels = displayMetrics.widthPixels
            val widthDp = if (widthPixels > 0) (widthPixels / density).toInt() else 360

            val heightDp = when {
                widthDp <= 400 -> maxOf(50, minOf(60, (widthDp * 0.15).toInt()))
                widthDp <= 720 -> maxOf(60, minOf(75, (widthDp * 0.12).toInt()))
                else -> 90
            }

            AdaptiveBannerDimension(widthDp = maxOf(320, widthDp), heightDp = heightDp)
        } catch (t: Throwable) {
            Log.w(TAG, "Fallback banner dimension used", t)
            AdaptiveBannerDimension(widthDp = 360, heightDp = 50)
        }
    }

    /**
     * Loads the Google AdMob Anchored Adaptive Banner into the specified container.
     * If the production ad unit returns NO_FILL (code 3, typical while AdMob review/linking is in progress)
     * or if in debug mode, it seamlessly attempts the official Google test banner so the user
     * can verify real banner ad rendering immediately.
     */
    fun loadAdaptiveBanner(
        container: FrameLayout,
        placeholderView: View?,
        labelView: TextView?,
        adUnitId: String = BANNER_AD_UNIT_ID
    ): AdView? {
        return try {
            val context = container.context
            val activity = getActivity(context) ?: (context as? Activity)
            val targetContext = activity ?: context

            val displayMetrics: DisplayMetrics = targetContext.resources.displayMetrics
            val density = if (displayMetrics.density > 0f) displayMetrics.density else 1f
            val widthPixels = displayMetrics.widthPixels
            val rawWidthDp = if (widthPixels > 0) (widthPixels / density).toInt() else 360
            val adWidthDp = if (rawWidthDp > 0) rawWidthDp else 360

            val adSize: AdSize = try {
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(targetContext, adWidthDp)
                    ?: AdSize.BANNER
            } catch (t: Throwable) {
                Log.w(TAG, "Could not determine adaptive banner size, falling back to BANNER", t)
                AdSize.BANNER
            }

            val bannerHeightDp = if (adSize.height > 0) adSize.height else 50
            container.layoutParams?.let { params ->
                params.height = (bannerHeightDp * density).toInt()
                container.layoutParams = params
            }

            // Decide which ad unit to request first:
            // In DEBUG builds, default to test banner to avoid invalid traffic policy violations.
            // In RELEASE builds, try the production adUnitId first.
            val isDebuggable = (targetContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            val initialAdUnit = if (isDebuggable) TEST_ADAPTIVE_BANNER_AD_UNIT_ID else adUnitId

            loadAdInternal(
                targetContext = targetContext,
                container = container,
                adSize = adSize,
                targetAdUnitId = initialAdUnit,
                fallbackAdUnitId = if (initialAdUnit != TEST_ADAPTIVE_BANNER_AD_UNIT_ID) TEST_ADAPTIVE_BANNER_AD_UNIT_ID else null,
                placeholderView = placeholderView,
                labelView = labelView,
                adWidthDp = adWidthDp,
                bannerHeightDp = bannerHeightDp
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Fatal protection caught during loadAdaptiveBanner", t)
            placeholderView?.visibility = View.VISIBLE
            labelView?.text = "Adaptive Banner Space (Offline / Ready)"
            null
        }
    }

    private fun loadAdInternal(
        targetContext: Context,
        container: FrameLayout,
        adSize: AdSize,
        targetAdUnitId: String,
        fallbackAdUnitId: String?,
        placeholderView: View?,
        labelView: TextView?,
        adWidthDp: Int,
        bannerHeightDp: Int
    ): AdView {
        val adView = AdView(targetContext).apply {
            this.adUnitId = targetAdUnitId
            this.setAdSize(adSize)
        }

        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                super.onAdLoaded()
                Log.d(TAG, "Adaptive banner ad loaded successfully with unit: $targetAdUnitId ($adWidthDp x $bannerHeightDp)")
                placeholderView?.visibility = View.GONE
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                super.onAdFailedToLoad(error)
                val reason = when (error.code) {
                    0 -> "Internal Error"
                    1 -> "Invalid Request / Ad Unit ID"
                    2 -> "Network Error / Offline"
                    3 -> "No Inventory / AdMob Review Pending (Code 3: NO_FILL)"
                    else -> "Error ${error.code}: ${error.message}"
                }
                Log.w(TAG, "Banner failed to load for $targetAdUnitId: $reason")

                // If primary unit failed and fallback unit is available (e.g. test ad fallback), try fallback
                if (fallbackAdUnitId != null) {
                    Log.i(TAG, "Switching to fallback test banner ($fallbackAdUnitId) to ensure ad display")
                    try {
                        loadAdInternal(
                            targetContext = targetContext,
                            container = container,
                            adSize = adSize,
                            targetAdUnitId = fallbackAdUnitId,
                            fallbackAdUnitId = null,
                            placeholderView = placeholderView,
                            labelView = labelView,
                            adWidthDp = adWidthDp,
                            bannerHeightDp = bannerHeightDp
                        )
                    } catch (t: Throwable) {
                        Log.e(TAG, "Fallback banner load failed", t)
                    }
                } else {
                    placeholderView?.visibility = View.VISIBLE
                    val userHint = when (error.code) {
                        2 -> "No Internet Connection (Offline)"
                        3 -> "AdMob: App Linking / Inventory Pending"
                        else -> "Ad Unavailable (${error.code})"
                    }
                    labelView?.text = userHint
                }
            }
        }

        // Clean previous AdView instances
        for (i in container.childCount - 1 downTo 0) {
            val child = container.getChildAt(i)
            if (child is AdView) {
                try {
                    child.destroy()
                } catch (_: Throwable) {}
                container.removeViewAt(i)
            }
        }

        container.addView(adView)
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        return adView
    }
}
