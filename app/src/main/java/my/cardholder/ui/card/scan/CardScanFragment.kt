package my.cardholder.ui.card.scan

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment
import javax.inject.Inject

@AndroidEntryPoint
class CardScanFragment : BaseComposeFragment() {

    @Inject
    lateinit var preview: Preview

    @Inject
    lateinit var imageAnalysis: ImageAnalysis

    @Inject
    lateinit var selector: CameraSelector

    override val viewModel: CardScanViewModel by viewModels()

    @Composable
    override fun Screen() {
        CardScanScreen(
            viewModel = viewModel,
            snackbarHostState = snackbarHostState,
            camera = ScanCamera(preview, imageAnalysis, selector),
        )
    }
}
