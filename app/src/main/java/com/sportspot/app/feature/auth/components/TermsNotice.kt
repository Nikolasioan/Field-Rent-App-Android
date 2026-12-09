package com.sportspot.app.feature.auth.components

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import com.sportspot.app.R
import com.sportspot.app.core.util.LegalDocument
import com.sportspot.app.core.util.LegalLinks

/**
 * "By signing up you accept the Terms of Service and the Privacy Policy", with both names as links
 * that open the pages in the browser. [template] has `%1$s` (terms) and `%2$s` (privacy).
 */
@Composable
fun TermsNotice(@StringRes template: Int, modifier: Modifier = Modifier) {
    val text = legalText(
        template = stringResource(template),
        terms = stringResource(R.string.legal_terms) to LegalLinks.url(LegalDocument.TERMS),
        privacy = stringResource(R.string.legal_privacy) to LegalLinks.url(LegalDocument.PRIVACY),
        linkStyle = TextLinkStyles(
            SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold),
            pressedStyle = SpanStyle(textDecoration = TextDecoration.Underline),
        ),
    )
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** Replaces `%1$s` / `%2$s` in [template] with linked labels, keeping translators free to reorder them. */
internal fun legalText(
    template: String,
    terms: Pair<String, String>,
    privacy: Pair<String, String>,
    linkStyle: TextLinkStyles? = null,
): AnnotatedString = buildAnnotatedString {
    val links = mapOf("%1\$s" to terms, "%2\$s" to privacy)
    var rest = template
    while (rest.isNotEmpty()) {
        val next = links.keys
            .mapNotNull { key -> rest.indexOf(key).takeIf { it >= 0 }?.let { index -> index to key } }
            .minByOrNull { it.first }
        if (next == null) {
            append(rest)
            break
        }
        val (index, key) = next
        append(rest.substring(0, index))
        val (label, url) = links.getValue(key)
        withLink(LinkAnnotation.Url(url, linkStyle)) { append(label) }
        rest = rest.substring(index + key.length)
    }
}
