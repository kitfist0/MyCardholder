package my.cardholder.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * The elements that move from a screen to the one opened from it and back, as the shared elements
 * of the fragment transitions did. An element is matched with the one of the same kind and [id]
 * on the other screen, e.g. the name of the card of that id.
 */
enum class SharedElement(val isImage: Boolean = false) {
    CARD,
    CARD_LOGO(isImage = true),
    CARD_BARCODE(isImage = true),
    CARD_NAME,
    CARD_CONTENT,
    CARD_CATEGORY,
    CARD_COMMENT,
    CARD_EDIT_BUTTON,
    CARD_SEARCH,
    CATEGORY_NAME,
}

private data class SharedElementKey(val element: SharedElement, val id: Long)

/** The duration of the move transition of the fragments */
const val SHARED_ELEMENT_DURATION_MS = 300

private val sharedElementBoundsTransform = BoundsTransform { _, _ ->
    tween(SHARED_ELEMENT_DURATION_MS, easing = FastOutSlowInEasing)
}

/** The scope of the shared elements of the nav host, null outside of it, e.g. in previews */
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The scope of the transition of the destination composed, null outside of the nav host */
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Moves this element from the screen it is shared with while this screen is opened or closed.
 * Images keep their content and only move; other elements also crossfade with the one they are
 * shared with, as their texts and backgrounds differ. Outside of the nav host it changes nothing.
 */
@Composable
fun Modifier.shared(element: SharedElement, id: Long = 0): Modifier {
    val transitionScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalNavAnimatedVisibilityScope.current ?: return this
    return with(transitionScope) {
        val state = rememberSharedContentState(SharedElementKey(element, id))
        if (element.isImage) {
            sharedElement(state, visibilityScope, boundsTransform = sharedElementBoundsTransform)
        } else {
            sharedBounds(state, visibilityScope, boundsTransform = sharedElementBoundsTransform)
        }
    }
}
