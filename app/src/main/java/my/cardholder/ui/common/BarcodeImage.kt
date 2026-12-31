package my.cardholder.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Size
import coil.transform.RoundedCornersTransformation
import my.cardholder.R
import java.io.File

/**
 * The barcode image of [barcodeFile] with rounded corners, in its original size, so it stays sharp
 * when it is scaled to fit. Shows nothing until it is loaded, but takes its place.
 */
@Composable
fun BarcodeImage(
    barcodeFile: File?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = dimensionResource(R.dimen.barcode_image_corners),
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val cornerRadiusPx = with(LocalDensity.current) { cornerRadius.toPx() }
    val barcode by produceState<ImageBitmap?>(initialValue = null, barcodeFile, cornerRadiusPx) {
        value = null
        if (barcodeFile != null && !isPreview) {
            val request = ImageRequest.Builder(context)
                .data(barcodeFile)
                .size(Size.ORIGINAL)
                .allowHardware(false)
                .transformations(RoundedCornersTransformation(cornerRadiusPx))
                .build()
            val result = context.imageLoader.execute(request) as? SuccessResult
            value = result?.drawable?.toBitmap()?.asImageBitmap()
        }
    }
    val loadedBarcode = barcode
    if (loadedBarcode != null) {
        Image(
            bitmap = loadedBarcode,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Fit,
        )
    } else {
        // Takes its place while it loads, e.g. for a shared element to move from the start
        Box(modifier)
    }
}
