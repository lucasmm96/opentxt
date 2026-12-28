package com.opentxt.app.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.opentxt.app.BuildConfig
import java.lang.ref.WeakReference

/**
 * Shows a full-screen App Open ad every time the app comes to the foreground,
 * including the very first launch after installation.
 *
 * Lives for the whole process, owned by [com.opentxt.app.OpentxtApplication]:
 * [ProcessLifecycleOwner.onStart] fires once per background-to-foreground
 * transition, not on every Activity recreation (rotation, theme change,
 * language change), which is what makes "every time it opens" mean what it
 * sounds like instead of firing on every configuration change.
 *
 * The ad is *requested* as early as possible (in [start], from
 * `Application.onCreate`) but it does not arrive for a second or two, whereas
 * [onStart] fires a few hundred milliseconds into a cold start. So the show
 * has to be attempted twice: once when the app comes forward, and again when
 * the load finally lands — see [onAdLoaded]. Without that second attempt a
 * cold start never shows anything, because the only ad in memory is the one
 * that arrived after the decision to show was already made.
 */
class AppOpenAdManager(private val application: Application) :
    DefaultLifecycleObserver,
    Application.ActivityLifecycleCallbacks {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    private var isShowingAd = false
    private var isInForeground = false

    /**
     * Whether this foreground transition still owes the user an ad.
     *
     * Set by [onStart] and cleared as soon as an ad is shown. It is what stops
     * a late arrival from being shown twice, and what stops the ad that
     * [loadAd] re-requests after a dismissal from popping straight back up.
     */
    private var isWaitingForAd = false

    private var currentActivity: WeakReference<Activity>? = null

    fun start() {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        loadAd()
    }

    override fun onStart(owner: LifecycleOwner) {
        isInForeground = true
        isWaitingForAd = true
        showAdIfAvailable()
    }

    override fun onStop(owner: LifecycleOwner) {
        isInForeground = false
        // Leaving the app cancels whatever this foreground transition was
        // still waiting for; coming back sets it again.
        isWaitingForAd = false
    }

    private fun loadAd() {
        if (isLoadingAd || appOpenAd != null) return
        isLoadingAd = true
        AppOpenAd.load(
            application,
            BuildConfig.APP_OPEN_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    isLoadingAd = false
                    appOpenAd = ad
                    // The load outlives the onStart that asked for it, so this
                    // is the attempt that actually shows an ad on a cold start.
                    if (isInForeground) showAdIfAvailable()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingAd = false
                    // An App Open ad that never fills looks exactly like an App
                    // Open ad that was never requested, so the reason has to be
                    // readable from logcat: `adb logcat -s Ads:*`.
                    Log.w(TAG, "App Open ad failed to load: code=${error.code} ${error.message}")
                }
            },
        )
    }

    private fun showAdIfAvailable() {
        if (isShowingAd || !isWaitingForAd) return
        val ad = appOpenAd
        val activity = currentActivity?.get()
        if (ad == null || activity == null) {
            // Not loaded yet, or no resumed Activity to hang it on. Either way
            // the wait continues: onAdLoaded or the next onStart picks it up.
            loadAd()
            return
        }
        isWaitingForAd = false

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                isShowingAd = true
            }

            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowingAd = false
                loadAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                isShowingAd = false
                loadAd()
            }
        }
        ad.show(activity)
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    private companion object {
        const val TAG = "AppOpenAdManager"
    }
}
