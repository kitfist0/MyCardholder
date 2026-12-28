package my.cardholder.ui.card

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import my.cardholder.util.ContentColor

/**
 * Compose counterpart of [CardSystemBarsAppearance]: makes the system bar icons readable on [cardColor]
 * lying under them while the screen is resumed, and restores them on pause.
 *
 * @param cardColor the card color, or null while it is unknown, which leaves the system bars as they are
 */
@Composable
fun CardSystemBarsEffect(cardColor: Int?, isNavigationBarOnCard: Boolean = false) {
    val window = LocalActivity.current?.window
    LifecycleResumeEffect(window, cardColor, isNavigationBarOnCard) {
        if (window == null || cardColor == null) {
            return@LifecycleResumeEffect onPauseOrDispose {}
        }
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val lightStatusBars = controller.isAppearanceLightStatusBars
        val lightNavigationBars = controller.isAppearanceLightNavigationBars
        // "Light" bars are the ones with dark icons
        val darkIcons = ContentColor.prefersDarkContent(cardColor)
        controller.isAppearanceLightStatusBars = darkIcons
        if (isNavigationBarOnCard) {
            controller.isAppearanceLightNavigationBars = darkIcons
        }
        onPauseOrDispose {
            controller.isAppearanceLightStatusBars = lightStatusBars
            controller.isAppearanceLightNavigationBars = lightNavigationBars
        }
    }
}
