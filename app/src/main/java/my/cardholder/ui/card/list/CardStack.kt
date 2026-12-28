package my.cardholder.ui.card.list

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Wallet-like single-column list, where cards lie in a stack like real ones:
 * - every card covers the previous one, leaving only its top [STRIDE] visible, and casts a soft
 *   shadow on it, so that cards of one color don't merge;
 * - cards scrolled to the top gather into a compact pile there, showing the top edges of the last
 *   [MAX_VISIBLE_EDGES] cards, each a bit smaller, while older ones fade out;
 * - pulling the list down at its top spreads the cards apart, and they spring back on release.
 */
object CardStack {

    /**
     * The visible top of a card that the next one covers: leaves its logo, name and category
     * (shown in the top end corner in a stack) visible, hiding its number
     */
    val STRIDE = 160.dp

    /** The visible top edge of a card in the pile */
    val EDGE = 8.dp

    val SHADOW_HEIGHT = 8.dp

    const val MAX_VISIBLE_EDGES = 3

    /** Above the first card, for the edges of the cards in the pile */
    val TOP_SPACE = EDGE * MAX_VISIBLE_EDGES

    /**
     * Space above the screen where cards scrolled past the top are still laid out, so that they
     * stay in the pile until they have faded out of it
     */
    val PILE_LAYOUT_SPACE = STRIDE * (MAX_VISIBLE_EDGES + 1)

    val MAX_SPREAD = 120.dp

    // How much smaller each card in the pile is than the one in front of it
    private const val SCALE_STEP = 0.04f

    // Extra gap that each next card gets per pixel of spread
    private const val SPREAD_PER_CARD = 0.3f

    /**
     * Places a card of the stack: gathered into the pile when it is scrolled past the place of the
     * first card, where the front card of the pile stops, or moved down by the [spread]. The dragged
     * card is moved by dragging alone.
     */
    fun Modifier.cardStackItem(
        gridState: LazyGridState,
        key: Any,
        spread: CardStackSpread,
        isDragged: Boolean,
    ): Modifier = graphicsLayer {
        val item = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }
        if (item == null || isDragged) {
            return@graphicsLayer
        }
        // From the end of the list's top padding, where the first card lies when the list is at its top
        val top = item.offset.y.toFloat()
        val pileFrontTopPx = 0f
        val scrolledPast = pileFrontTopPx - top
        if (scrolledPast > 0) {
            // How many cards have already slid over this one (fractional while sliding)
            val coveredBy = scrolledPast / STRIDE.toPx()
            val depth = coveredBy.coerceAtMost(MAX_VISIBLE_EDGES.toFloat())
            val scale = 1f - SCALE_STEP * depth
            transformOrigin = TransformOrigin(0.5f, 0f)
            translationY = pileFrontTopPx - EDGE.toPx() * depth - top
            scaleX = scale
            scaleY = scale
            alpha = (1f - (coveredBy - MAX_VISIBLE_EDGES)).coerceIn(0f, 1f)
        } else {
            translationY = spread.px * SPREAD_PER_CARD * item.index
        }
    }

    /**
     * Lays the list out [extraPx] higher than it is, above the screen, where cards scrolled past
     * the top must still be laid out to be shown in the pile. Its top content padding must be as
     * much larger.
     */
    fun Modifier.extendedUp(extraPx: Int): Modifier = layout { measurable, constraints ->
        val placeable = measurable.measure(
            constraints.copy(
                minHeight = constraints.minHeight + extraPx,
                maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + extraPx else constraints.maxHeight,
            )
        )
        layout(placeable.width, placeable.height - extraPx) {
            placeable.place(0, -extraPx)
        }
    }
}

/**
 * Replaces the overscroll stretch at the top of the stack with spreading the cards apart:
 * pulling the list down spreads them, and they spring back on release.
 */
class CardStackSpread(private val maxSpreadPx: Float) : OverscrollEffect {

    private companion object {
        // Share of the pull distance turned into spreading the cards apart
        const val PULL_RESISTANCE = 0.5f
        const val RELEASE_DURATION_MS = 300
        const val ABSORB_DURATION_MS = 350
        const val ABSORB_VELOCITY_FACTOR = 0.03f
    }

    /** How far the cards are spread apart */
    var px by mutableFloatStateOf(0f)
        private set

    override val isInProgress: Boolean
        get() = px != 0f

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        if (source != NestedScrollSource.UserInput) {
            return performScroll(delta)
        }
        // Pushing the list up first brings the spread cards back together
        val unspread = if (px > 0f && delta.y < 0f) maxOf(delta.y, -px / PULL_RESISTANCE) else 0f
        px = (px + unspread * PULL_RESISTANCE).coerceAtLeast(0f)
        val remaining = delta.copy(y = delta.y - unspread)
        val scrolled = performScroll(remaining)
        // Pulling down further than the top of the list spreads the cards
        val pulled = (remaining.y - scrolled.y).coerceAtLeast(0f)
        px = (px + pulled * PULL_RESISTANCE).coerceAtMost(maxSpreadPx)
        return Offset(scrolled.x, unspread + scrolled.y + pulled)
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        if (px > 0f) {
            animateTo(0f, RELEASE_DURATION_MS)
            return
        }
        // A fling that reaches the top spreads the cards for a moment
        val leftover = performFling(velocity)
        if (leftover.y > 0f) {
            val peak = (leftover.y * ABSORB_VELOCITY_FACTOR).coerceAtMost(maxSpreadPx / 2)
            animateTo(peak, ABSORB_DURATION_MS / 3)
            animateTo(0f, ABSORB_DURATION_MS * 2 / 3)
        }
    }

    private suspend fun animateTo(target: Float, durationMs: Int) {
        animate(
            initialValue = px,
            targetValue = target,
            animationSpec = tween(durationMs, easing = LinearOutSlowInEasing),
        ) { value, _ -> px = value }
    }
}

/**
 * The shadow that a card of the stack casts on the card it covers, around its top edge.
 * A shadow of elevation wouldn't do: it falls below a card, where the next card covers it,
 * and is hardly visible at the top edge.
 */
class CardStackShadow(private val shadowHeightPx: Float, private val cornerRadiusPx: Float) {

    private companion object {
        // Of black, at the top edge of the covering card
        const val SHADOW_ALPHA = 0.12f
    }

    /**
     * [shadowHeightPx] above the top edge of a card, and down to the end of its rounded corners.
     * Each pixel is as dark as it is close to the outline of the card, and the card itself is left
     * transparent. It is drawn once, with the corners at its ends and one column of the straight
     * edge between them, which is stretched to the width of each card, as a nine-patch.
     */
    private val bitmap: ImageBitmap by lazy {
        val capWidth = ceil(cornerRadiusPx).toInt().coerceAtLeast(1)
        val edgeTop = ceil(shadowHeightPx).toInt().coerceAtLeast(1)
        val width = 2 * capWidth + 1
        val height = edgeTop + capWidth
        val pixels = IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            // The right corner mirrors the left one
            val capX = if (x > capWidth) width - 1 - x else x
            shadowColor(distanceToCard(capX + 0.5f, y + 0.5f - edgeTop))
        }
        createBitmap(width, height)
            .apply { setPixels(pixels, 0, width, 0, 0, width, height) }
            .asImageBitmap()
    }

    /**
     * Distance of a point to the outline of a card whose top left corner is at 0, 0, and whose
     * top edge is straight from x = [cornerRadiusPx]. Negative inside the card.
     */
    private fun distanceToCard(x: Float, y: Float): Float {
        return if (x >= cornerRadiusPx) {
            -y
        } else {
            if (y >= cornerRadiusPx) -x else hypot(x - cornerRadiusPx, y - cornerRadiusPx) - cornerRadiusPx
        }
    }

    private fun shadowColor(distance: Float): Int {
        // Half a pixel of the outline is smoothed, as the card's own edge is
        val coverage = (distance + 0.5f).coerceIn(0f, 1f)
        val strength = (1f - distance / shadowHeightPx).coerceIn(0f, 1f)
        val alpha = (SHADOW_ALPHA * strength * coverage * 255).roundToInt()
        return alpha shl 24
    }

    /** Draws the shadow around the top edge of a card of the draw scope's size */
    fun DrawScope.drawShadow() {
        val capWidth = cornerRadiusPx.roundToInt()
        val width = size.width.roundToInt()
        if (width <= 2 * capWidth) {
            return
        }
        val top = -shadowHeightPx.roundToInt()
        val height = bitmap.height
        val bitmapCapWidth = bitmap.width / 2
        // The rounded corners at both ends, and the straight edge stretched between them
        drawPart(0, bitmapCapWidth, 0, capWidth, top, height)
        drawPart(bitmapCapWidth, 1, capWidth, width - 2 * capWidth, top, height)
        drawPart(bitmapCapWidth + 1, bitmapCapWidth, width - capWidth, capWidth, top, height)
    }

    private fun DrawScope.drawPart(sourceLeft: Int, sourceWidth: Int, left: Int, width: Int, top: Int, height: Int) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(sourceLeft, 0),
            srcSize = IntSize(sourceWidth, bitmap.height),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(width, height),
        )
    }
}
