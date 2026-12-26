package my.cardholder.util.ext

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import my.cardholder.util.Text

/** Compose counterpart of [textToString] */
@Composable
fun Text.asString(): String {
    return when (this) {
        is Text.Resource -> stringResource(resId)
        is Text.ResourceAndParams -> stringResource(resId, *params.toTypedArray())
        is Text.Simple -> text
    }
}

/**
 * The string resource with its only `%s` replaced by [arg] in bold.
 * The placeholder is replaced, not searched for after formatting, so text equal to [arg] is not made bold.
 */
@Composable
fun stringResourceWithBoldArg(@StringRes resId: Int, arg: String): AnnotatedString {
    val parts = stringResource(resId).split(PLACEHOLDER, limit = 2)
    if (parts.size < 2) return AnnotatedString(parts.first())
    return buildAnnotatedString {
        append(parts[0])
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(arg) }
        append(parts[1])
    }
}

private const val PLACEHOLDER = "%s"
