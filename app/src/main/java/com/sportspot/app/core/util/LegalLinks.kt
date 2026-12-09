package com.sportspot.app.core.util

import com.sportspot.app.BuildConfig
import java.util.Locale

/** Public pages served by the API (also used as the policy links in the Google and Facebook consoles). */
enum class LegalDocument(val path: String) { TERMS("terms"), PRIVACY("privacy") }

object LegalLinks {
    fun url(document: LegalDocument, locale: Locale = Locale.getDefault()): String {
        val lang = if (locale.language == "el") "el" else "en"
        return "${BuildConfig.API_BASE_URL}legal/${document.path}?lang=$lang"
    }
}
