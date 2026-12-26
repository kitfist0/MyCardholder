package my.cardholder.util.ext

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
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
