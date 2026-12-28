package my.cardholder.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import my.cardholder.util.LogoLoader

private val LOGO_SIZE = 128.dp
private val LOGO_PADDING = 8.dp
private val LOGO_CORNER_RADIUS = 16.dp

/**
 * The logo of [logoUrl] on a white rounded square, as [my.cardholder.util.ext.loadLogoImage] shows it:
 * a website address shows the website's icon. Shows [defaultDrawableRes] until the logo is loaded,
 * and when it can't be.
 */
@Composable
fun LogoImage(
    logoUrl: String?,
    @DrawableRes defaultDrawableRes: Int,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isPreview = LocalInspectionMode.current
    val logo by produceState<ImageBitmap?>(initialValue = null, logoUrl) {
        value = null
        val url = logoUrl?.ifEmpty { null }
        if (url != null && !isPreview) {
            value = with(density) {
                LogoLoader(context).loadBitmap(
                    imageUrl = url,
                    sizePx = LOGO_SIZE.roundToPx(),
                    paddingPx = LOGO_PADDING.roundToPx(),
                    cornerRadiusPx = LOGO_CORNER_RADIUS.roundToPx(),
                    // Waits as long as it takes, as the screen does, unlike widgets and shortcuts
                    timeoutMs = Long.MAX_VALUE,
                )
            }?.asImageBitmap()
        }
    }
    val shape = RoundedCornerShape(LOGO_CORNER_RADIUS)
    Box(
        modifier = modifier
            .shadow(elevation = 4.dp, shape = shape)
            .background(Color.White, shape),
    ) {
        val loadedLogo = logo
        if (loadedLogo != null) {
            Image(
                bitmap = loadedLogo,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(defaultDrawableRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
            )
        }
    }
}
