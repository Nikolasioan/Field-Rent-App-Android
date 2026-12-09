package com.sportspot.app

import android.app.Application
import com.facebook.FacebookSdk
import com.sportspot.app.core.auth.SocialAuthConfig
import com.sportspot.app.core.integrity.IntegrityTokenProvider
import com.sportspot.app.core.notifications.NotificationChannels
import com.sportspot.app.core.notifications.PushConfig
import com.sportspot.app.core.notifications.PushRegistrar
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SportSpotApplication : Application() {

    @Inject lateinit var pushRegistrar: PushRegistrar
    @Inject lateinit var integrity: IntegrityTokenProvider

    override fun onCreate() {
        super.onCreate()
        initFacebook()
        NotificationChannels.createAll(this)
        if (PushConfig.initialize(this)) pushRegistrar.start()
        integrity.warmUp()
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
