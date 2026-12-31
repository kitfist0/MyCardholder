package my.cardholder.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.flow.first

/**
 * Focuses [focusRequester], opening the keyboard for a text field, once [enabled] and the screen
 * is shown: its destination is resumed when the transition to it ends. The keyboard opening during
 * the transition stops a shared element that covers the screen from ending, and the screen stays undrawn.
 */
@Composable
fun FocusWhenShownEffect(focusRequester: FocusRequester, enabled: Boolean = true) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(enabled, lifecycle) {
        if (enabled) {
            lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
            focusRequester.requestFocus()
        }
    }
}
