package com.sportspot.app.feature.auth.components

import androidx.compose.ui.text.LinkAnnotation
import org.junit.Assert.assertEquals
import org.junit.Test

class LegalTextTest {

    private val terms = "Terms" to "https://example.com/terms"
    private val privacy = "Privacy" to "https://example.com/privacy"

    @Test
    fun `replaces both placeholders with linked labels`() {
        val text = legalText("By signing up you accept the %1\$s and the %2\$s.", terms, privacy)
        assertEquals("By signing up you accept the Terms and the Privacy.", text.text)
        val links = text.getLinkAnnotations(0, text.length).map { (it.item as LinkAnnotation.Url).url to text.substring(it.start, it.end) }
        assertEquals(listOf("https://example.com/terms" to "Terms", "https://example.com/privacy" to "Privacy"), links)
    }

    @Test
    fun `keeps the translator's order`() {
        val text = legalText("%2\$s, then %1\$s", terms, privacy)
        assertEquals("Privacy, then Terms", text.text)
    }
}
