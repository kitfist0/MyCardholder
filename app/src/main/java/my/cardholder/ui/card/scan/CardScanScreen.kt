package my.cardholder.ui.card.scan

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.ScanResult
import my.cardholder.data.model.SupportedFormat
import my.cardholder.theme.CardholderTheme

@Composable
fun CardScanScreen(
    viewModel: CardScanViewModel,
    snackbarHostState: SnackbarHostState,
    camera: ScanCamera = rememberScanCamera(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val fileSelectionLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        viewModel.onBarcodeFileSelectionRequestResult(uri?.toString())
    }
    LaunchedEffect(state.launchBarcodeFileSelectionRequest) {
        if (state.launchBarcodeFileSelectionRequest) {
            fileSelectionLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            viewModel.onBarcodeFileSelectionRequestLaunched()
        }
    }

    CardScanContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onPreliminaryResultClick = viewModel::onPreliminaryResultButtonClicked,
        onSelectFileClick = viewModel::onSelectFileFabClicked,
        onAddManuallyClick = viewModel::onAddManuallyFabClicked,
        cameraPreview = {
            ScanCameraPreview(
                camera = camera,
                onImage = viewModel::onNewCameraImage,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@Composable
private fun CardScanContent(
    state: CardScanState,
    snackbarHostState: SnackbarHostState,
    onPreliminaryResultClick: () -> Unit,
    onSelectFileClick: () -> Unit,
    onAddManuallyClick: () -> Unit,
    cameraPreview: @Composable () -> Unit,
) {
    // The preview goes under the status bar, and the bottom navigation already keeps the screen above the navigation bar
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            cameraPreview()
            ScanFrameOverlay(modifier = Modifier.fillMaxSize())
            AnimatedVisibility(
                visible = state.explanationIsVisible,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Text(
                    text = stringResource(R.string.card_scan_explanation_message),
                    modifier = Modifier
                        .widthIn(max = 250.dp)
                        .background(colorResource(R.color.explanation_background_color), CircleShape)
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                state.preliminaryScanResult?.let { scanResult ->
                    // Adds a card of the barcode found in the camera images
                    FilledTonalButton(
                        onClick = onPreliminaryResultClick,
                        modifier = Modifier.padding(48.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add_card),
                            contentDescription = null,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = scanResult.content,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SmallFloatingActionButton(
                        onClick = onSelectFileClick,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_photo_library),
                            contentDescription = stringResource(R.string.card_scan_select_file_fab_title),
                        )
                    }
                    if (state.addManuallyFabIsVisible) {
                        ExtendedFloatingActionButton(onClick = onAddManuallyClick) {
                            Text(stringResource(R.string.permission_add_manually_button_text))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CardScanContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardScanPreviewContent(
            state = CardScanState(
                explanationIsVisible = true,
                preliminaryScanResult = null,
                launchBarcodeFileSelectionRequest = false,
                addManuallyFabIsVisible = true,
            ),
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun CardScanContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardScanPreviewContent(
            state = CardScanState(
                explanationIsVisible = false,
                preliminaryScanResult = ScanResult.Success("5901234123457", SupportedFormat.EAN_13),
                launchBarcodeFileSelectionRequest = false,
                addManuallyFabIsVisible = false,
            ),
        )
    }
}

@Composable
private fun CardScanPreviewContent(state: CardScanState) {
    CardScanContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onPreliminaryResultClick = {},
        onSelectFileClick = {},
        onAddManuallyClick = {},
        cameraPreview = { Box(Modifier.fillMaxSize().background(Color.DarkGray)) },
    )
}
