package my.cardholder.ui.card.scan

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.concurrent.futures.await
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

/** The camera use cases of the scan screen, provided by Hilt to its fragment */
class ScanCamera(
    val preview: Preview,
    val imageAnalysis: ImageAnalysis,
    val selector: CameraSelector,
)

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
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    AndroidView(
        factory = { PreviewView(it).also { view -> previewView = view } },
        modifier = modifier,
    )

    LifecycleResumeEffect(camera, previewView) {
        val view = previewView
        var cameraProvider: ProcessCameraProvider? = null
        val bindJob = view?.let {
            scope.launch {
                val provider = ProcessCameraProvider.getInstance(context).await()
                cameraProvider = provider
                provider.unbindAll()
                camera.preview.surfaceProvider = view.surfaceProvider
                camera.imageAnalysis.setAnalyzer(analysisExecutor) { image -> currentOnImage(image) }
                provider.bindToLifecycle(lifecycleOwner, camera.selector, camera.preview, camera.imageAnalysis)
            }
        }
        onPauseOrDispose {
            bindJob?.cancel()
            camera.imageAnalysis.clearAnalyzer()
            cameraProvider?.unbindAll()
        }
    }
}
