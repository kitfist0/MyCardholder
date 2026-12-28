package my.cardholder.ui.card.scan

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import my.cardholder.util.ScanFrameCalculator

private val FRAME_CORNER_RADIUS = 16.dp
private val FRAME_STROKE_WIDTH = 2.dp
private val SCRIM_COLOR = Color(0xAA000000)

/**
 * Draws a dimmed scrim over the camera preview with a square cutout in the center, guiding the
 * user to place a barcode or QR code within it. This is the same area barcode detection is
 * restricted to, see [ScanFrameCalculator.isWithinScanFrame].
 */
@Composable
fun ScanFrameOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val (left, top) = ScanFrameCalculator().calculateScanFrameOffset(size.width.toInt(), size.height.toInt())
        val frameTopLeft = Offset(left.toFloat(), top.toFloat())
        val frameSize = Size(size.width - 2 * left, size.height - 2 * top)
        val cornerRadius = CornerRadius(FRAME_CORNER_RADIUS.toPx())
        val cutout = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(size.toRect())
            addRoundRect(RoundRect(frameTopLeft.x, frameTopLeft.y, frameTopLeft.x + frameSize.width, frameTopLeft.y + frameSize.height, cornerRadius))
        }
        drawPath(cutout, SCRIM_COLOR)
        drawRoundRect(
            color = Color.White,
            topLeft = frameTopLeft,
            size = frameSize,
            cornerRadius = cornerRadius,
            style = Stroke(width = FRAME_STROKE_WIDTH.toPx()),
        )
    }
}
