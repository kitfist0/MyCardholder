package my.cardholder.ui.card.crop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import my.cardholder.R
import my.cardholder.theme.CardholderTheme

@Composable
fun CardCropScreen(
    viewModel: CardCropViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The crop view has no Compose counterpart, so it's kept here to start cropping from the state
    var cropImageView by remember { mutableStateOf<CropImageView?>(null) }
    LaunchedEffect(state, cropImageView) {
        val view = cropImageView ?: return@LaunchedEffect
        val selectionState = state as? CardCropState.Selection ?: return@LaunchedEffect
        if (selectionState.startProcessingEvent) {
            view.croppedImageAsync()
            viewModel.onProcessingStarted()
        }
    }

    CardCropContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkFabClicked,
        cropImage = {
            CropImage(
                state = state,
                // The cropped image is saved to a cache file, so only its uri goes to the view model
                onCropped = viewModel::onProcessingCompleted,
                onViewCreated = { cropImageView = it },
            )
        },
    )
}

@Composable
private fun CardCropContent(
    state: CardCropState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
    cropImage: @Composable () -> Unit,
) {
    val isSelection = state is CardCropState.Selection
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
            ) {
                cropImage()
            }
            if (isSelection) {
                ExtendedFloatingActionButton(
                    onClick = onOkClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 32.dp, vertical = 64.dp),
                ) {
                    Icon(painter = painterResource(R.drawable.ic_done), contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.card_crop_fab_title))
                }
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

/**
 * The crop view of the selected image. It stays while the image is processed, only hidden,
 * as it reports the cropped image once the cropping started by it is done.
 */
@Composable
private fun CropImage(
    state: CardCropState,
    onCropped: (String?) -> Unit,
    onViewCreated: (CropImageView) -> Unit,
) {
    if (LocalInspectionMode.current) {
        return
    }
    AndroidView(
        factory = { context ->
            CropImageView(context).apply {
                setImageCropOptions(CropImageOptions())
                setOnCropImageCompleteListener { _, result -> onCropped(result.uriContent?.toString()) }
                onViewCreated(this)
            }
        },
        modifier = Modifier.fillMaxSize(),
        update = { view ->
            val selectionState = state as? CardCropState.Selection
            view.isVisible = selectionState != null
            if (selectionState != null && view.imageUri == null) {
                view.setImageUriAsync(selectionState.selectedImageUri.toUri())
            }
        },
    )
}

@Preview(name = "Light")
@Composable
private fun CardCropContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardCropContent(
            state = CardCropState.Selection(selectedImageUri = "", startProcessingEvent = false),
            snackbarHostState = remember { SnackbarHostState() },
            onOkClick = {},
            cropImage = {},
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun CardCropContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardCropContent(
            state = CardCropState.Processing,
            snackbarHostState = remember { SnackbarHostState() },
            onOkClick = {},
            cropImage = {},
        )
    }
}
