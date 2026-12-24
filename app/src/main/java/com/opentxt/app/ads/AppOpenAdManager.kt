package com.opentxt.app.ads

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.opentxt.app.BuildConfig
import com.opentxt.app.data.AdsRepository
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

/**
 * Shows a full-screen App Open ad every time the app returns to the
 * foreground — except on the very first launch ever, so the first thing a new
 * user sees is the app, not an ad.
 *
 * Lives for the whole process, owned by [com.opentxt.app.OpentxtApplication]:
 * [ProcessLifecycleOwner.onStart] fires once per background-to-foreground
 * transition, not on every Activity recreation (rotation, theme change,
 * language change), which is what makes "every time it opens" mean what it
 * sounds like instead of firing on every configuration change.
 */
class AppOpenAdManager(private val application: Application) :
    DefaultLifecycleObserver,
    Application.ActivityLifecycleCallbacks {

    private val repository = AdsRepository(application)
    private val scope = ProcessLifecycleOwner.get().lifecycleScope

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    private var isShowingAd = false
    private var currentActivity: WeakReference<Activity>? = null

    fun start() {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        loadAd()
    }

    override fun onStart(owner: LifecycleOwner) {
        scope.launch {
            if (!repository.hasOpenedBeforeNow()) {
                // First launch ever: just remember it happened, show nothing.
                repository.markOpened()
                return@launch
            }
            showAdIfAvailable()
        }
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
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoadingAd = false
                }
            },
        )
    }

    private fun showAdIfAvailable() {
        if (isShowingAd) return
        val ad = appOpenAd
        val activity = currentActivity?.get()
        if (ad == null || activity == null) {
            loadAd()
            return
        }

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
}
