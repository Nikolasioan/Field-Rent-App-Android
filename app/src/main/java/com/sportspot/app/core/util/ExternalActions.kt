package com.sportspot.app.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

/** Opens other apps (dialer, email, maps, browser, share sheet). Never fails silently with a crash. */
object ExternalActions {

    fun dial(context: Context, phone: String) =
        launch(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}")))

    fun email(context: Context, address: String, subject: String? = null) {
        val uri = Uri.parse("mailto:${Uri.encode(address)}" + (subject?.let { "?subject=${Uri.encode(it)}" } ?: ""))
        launch(context, Intent(Intent.ACTION_SENDTO, uri))
    }

    fun directions(context: Context, latitude: Double?, longitude: Double?, label: String, address: String) {
        val uri = if (latitude != null && longitude != null) {
            Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(label)})")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(address)}")
        }
        if (!launch(context, Intent(Intent.ACTION_VIEW, uri))) {
            val web = "https://www.google.com/maps/search/?api=1&query=" +
                Uri.encode(if (latitude != null && longitude != null) "$latitude,$longitude" else address)
            launch(context, Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }
    }

    fun openUrl(context: Context, url: String) {
        val uri = Uri.parse(url)
        if (uri.scheme != "https" && uri.scheme != "http") return
        runCatching { CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, uri) }
            .onFailure { launch(context, Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun share(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        launch(context, Intent.createChooser(send, null))
    }

    private fun launch(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
