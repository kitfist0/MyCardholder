package my.cardholder.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import my.cardholder.util.LogoLoader

/**
 * The logo of [logoUrl] as [my.cardholder.util.ext.loadLogoImage] shows it: padded on a white rounded
 * square, and a website address shows the website's icon. Shows [defaultDrawableRes] until the logo is
 * loaded, and when it can't be.
 */
@Composable
fun LogoImage(
    logoUrl: String?,
    @DrawableRes defaultDrawableRes: Int,
    modifier: Modifier = Modifier,
) {
    val logo = rememberLogoBitmap(logoUrl)
    if (logo != null) {
        Image(
            bitmap = logo,
            contentDescription = null,
            modifier = modifier,
        )
    } else {
        Image(
            painter = painterResource(defaultDrawableRes),
            contentDescription = null,
            modifier = modifier,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
        )
    }
}

/**
 * Loads the logo of [logoUrl] as a bitmap of [size], padded on a white rounded square; null until it is
 * loaded, and when it can't be. A new link replaces the logo of the previous one, e.g. while it's typed.
 */
@Composable
fun rememberLogoBitmap(
    logoUrl: String?,
    size: Dp = 128.dp,
    padding: Dp = 8.dp,
    cornerRadius: Dp = 16.dp,
): ImageBitmap? {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isPreview = LocalInspectionMode.current
    val logo by produceState<ImageBitmap?>(initialValue = null, logoUrl, size, padding, cornerRadius) {
        value = null
        val url = logoUrl?.ifEmpty { null }
        if (url != null && !isPreview) {
            value = with(density) {
                LogoLoader(context).loadBitmap(
                    imageUrl = url,
                    sizePx = size.roundToPx(),
                    paddingPx = padding.roundToPx(),
                    cornerRadiusPx = cornerRadius.roundToPx(),
                    // Waits as long as it takes, as the screens do, unlike widgets and shortcuts
                    timeoutMs = Long.MAX_VALUE,
                )
            }?.asImageBitmap()
        }
    }
    return logo
}
