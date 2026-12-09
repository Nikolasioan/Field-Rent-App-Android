package com.sportspot.app

import android.app.Application
import com.facebook.FacebookSdk
import com.sportspot.app.core.auth.SocialAuthConfig
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SportSpotApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initFacebook()
    }

    /** Facebook Login only; its automatic initialisation is turned off in the manifest. */
    @Suppress("DEPRECATION") // sdkInitialize is still the documented way to initialise on demand
    private fun initFacebook() {
        if (!SocialAuthConfig.facebookEnabled) return
        FacebookSdk.setApplicationId(BuildConfig.FACEBOOK_APP_ID)
        FacebookSdk.setClientToken(BuildConfig.FACEBOOK_CLIENT_TOKEN)
        FacebookSdk.setAutoLogAppEventsEnabled(false)
        FacebookSdk.setAdvertiserIDCollectionEnabled(false)
        FacebookSdk.sdkInitialize(this)
    }
}
