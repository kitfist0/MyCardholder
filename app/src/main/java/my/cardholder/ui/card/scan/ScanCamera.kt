package my.cardholder.ui.card.scan

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.concurrent.futures.await
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

/** The camera use cases of the scan screen */
class ScanCamera(
    val preview: Preview,
    val imageAnalysis: ImageAnalysis,
    val selector: CameraSelector,
)

/** The back camera, its preview and the analysis of its latest image, kept over recompositions */
@Composable
fun rememberScanCamera(): ScanCamera {
    return remember {
        ScanCamera(
            preview = Preview.Builder().build(),
            imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build(),
            selector = CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                .build(),
        )
    }
}

/**
 * The camera preview, whose images go to [onImage] while the screen is resumed. The camera is
 * released on pause, so that other apps and screens can use it.
 */
@Composable
fun ScanCameraPreview(
    camera: ScanCamera,
    onImage: (ImageProxy) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val currentOnImage by rememberUpdatedState(onImage)
    // One thread for the screen, as the images are analyzed one after another
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(analysisExecutor) {
        onDispose { analysisExecutor.shutdown() }
    }
    // The surface the preview asks for each time the camera is bound
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }

    surfaceRequest?.let { request ->
        CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }

    LifecycleResumeEffect(camera) {
        var cameraProvider: ProcessCameraProvider? = null
        val bindJob = scope.launch {
            val provider = ProcessCameraProvider.getInstance(context).await()
            cameraProvider = provider
            provider.unbindAll()
            camera.preview.setSurfaceProvider { request -> surfaceRequest = request }
            camera.imageAnalysis.setAnalyzer(analysisExecutor) { image -> currentOnImage(image) }
            provider.bindToLifecycle(lifecycleOwner, camera.selector, camera.preview, camera.imageAnalysis)
        }
        onPauseOrDispose {
            bindJob.cancel()
            camera.imageAnalysis.clearAnalyzer()
            cameraProvider?.unbindAll()
        }
    }
}
