package com.opentxt.app

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.opentxt.app.ads.AppOpenAdManager

/**
 * Initializes the Mobile Ads SDK once per process and keeps the App Open ad
 * manager alive for as long as the app is running — it has to live here
 * rather than in `MainActivity`, since it reacts to the *process* coming back
 * to the foreground, not to any one Activity's lifecycle.
 */
class OpentxtApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this)
        AppOpenAdManager(this).start()
    }
}
