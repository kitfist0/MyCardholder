package my.cardholder.util.ext

import android.content.res.Resources
import android.util.Patterns
import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import my.cardholder.util.Text

/** The string of [text], outside of composition, e.g. for a toast */
fun Resources.getString(text: Text): String {
    return when (text) {
        is Text.Resource -> getString(text.resId)
        is Text.ResourceAndParams -> getString(text.resId, *text.params.toTypedArray())
        is Text.Simple -> text.text
    }
}

/** Compose counterpart of [getString] */
@Composable
fun Text.asString(): String {
    return when (this) {
        is Text.Resource -> stringResource(resId)
        is Text.ResourceAndParams -> stringResource(resId, *params.toTypedArray())
        is Text.Simple -> text
    }
}

/** The string resource with its only `%s` replaced by [arg] in bold */
@Composable
fun stringResourceWithBoldArg(@StringRes resId: Int, arg: String): AnnotatedString {
    return stringResourceWithStyledArg(resId, arg, SpanStyle(fontWeight = FontWeight.Bold))
}

/**
 * The string resource with its only `%s` replaced by [arg] in [style].
 * The placeholder is replaced, not searched for after formatting, so text equal to [arg] is not styled.
 *
 * @param styleUntilEnd whether the text after [arg] is styled too
 */
@Composable
fun stringResourceWithStyledArg(
    @StringRes resId: Int,
    arg: String,
    style: SpanStyle,
    styleUntilEnd: Boolean = false,
): AnnotatedString {
    val parts = stringResource(resId).split(PLACEHOLDER, limit = 2)
    if (parts.size < 2) return AnnotatedString(parts.first())
    return buildAnnotatedString {
        append(parts[0])
        withStyle(style) {
            append(arg)
            if (styleUntilEnd) append(parts[1])
        }
        if (!styleUntilEnd) append(parts[1])
    }
}

private const val PLACEHOLDER = "%s"

/** The string resource with its web addresses as links, see [textWithWebLinks] */
@Composable
fun stringResourceWithWebLinks(@StringRes resId: Int): AnnotatedString {
    return textWithWebLinks(stringResource(resId))
}

/**
 * The text with its web addresses as links that open in a browser, as `android:autoLink="web"` does,
 * in the color of links of views. An address without a scheme, such as example.com, opens over http.
 */
@Composable
fun textWithWebLinks(text: String): AnnotatedString {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
        )
    )
    return remember(text, linkStyles) {
        buildAnnotatedString {
            var end = 0
            val matcher = Patterns.WEB_URL.matcher(text)
            while (matcher.find()) {
                append(text, end, matcher.start())
                val address = matcher.group()
                val url = if (address.contains("://")) address else "http://$address"
                withLink(LinkAnnotation.Url(url, linkStyles)) { append(address) }
                end = matcher.end()
            }
            append(text, end, text.length)
        }
    }
}
