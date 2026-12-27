package my.cardholder.ui.permission

import android.Manifest
import android.graphics.drawable.Animatable2
import android.graphics.drawable.AnimatedVectorDrawable
import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme

private const val CAMERA_PERMISSION = Manifest.permission.CAMERA

@Composable
fun PermissionScreen(
    viewModel: PermissionViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val shouldShowRationale = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, CAMERA_PERMISSION)
        viewModel.onCameraPermissionRequestResult(
            isGranted = isGranted,
            shouldShowRationale = shouldShowRationale,
        )
    }
    val barcodeFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onBarcodeFileSelectionRequestResult(uri?.toString())
    }

    // The permission may be granted in the app settings, so it is checked every time the screen is back
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResume()
    }
    LaunchedEffect(state) {
        val requiredState = state as? PermissionState.PermissionRequired ?: return@LaunchedEffect
        if (requiredState.launchBarcodeFileSelectionRequest) {
            barcodeFileLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            viewModel.onBarcodeFileSelectionRequestLaunched()
        } else if (requiredState.launchCameraPermissionRequest) {
            cameraPermissionLauncher.launch(CAMERA_PERMISSION)
            viewModel.onCameraPermissionRequestLaunched()
        }
    }

    PermissionContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onScanBarcodeFileClick = viewModel::onScanBarcodeFileButtonClicked,
        onGrantClick = viewModel::onGrantFabClicked,
    )
}

@Composable
private fun PermissionContent(
    state: PermissionState,
    snackbarHostState: SnackbarHostState,
    onScanBarcodeFileClick: () -> Unit,
    onGrantClick: () -> Unit,
) {
    val requiredState = state as? PermissionState.PermissionRequired
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // The image is centered in the upper half and the text starts in the middle of the screen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (requiredState != null) {
                        CardScanAnimation(modifier = Modifier.size(256.dp))
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (requiredState != null) {
                        Text(
                            text = stringResource(requiredState.rationaleTextStringRes),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }
                    TextButton(onClick = onScanBarcodeFileClick) {
                        Text(stringResource(R.string.permission_scan_barcode_file_button_text))
                    }
                }
            }
            if (requiredState != null) {
                // The overload with icon and text slots hides the text from accessibility services
                ExtendedFloatingActionButton(
                    onClick = onGrantClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_done), contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.permission_grant_button_text))
                }
            }
        }
    }
}

/**
 * The looped card scan animation.
 * Compose has no painter that restarts an animated vector, so the drawable is shown in an image view.
 */
@Composable
private fun CardScanAnimation(modifier: Modifier = Modifier) {
    val contentDescription = stringResource(R.string.permission_label)
    AndroidView(
        factory = { context ->
            ImageView(context).apply {
                this.contentDescription = contentDescription
                setImageResource(R.drawable.avd_card_scan)
                (drawable as? AnimatedVectorDrawable)?.let { animation ->
                    animation.registerAnimationCallback(
                        object : Animatable2.AnimationCallback() {
                            override fun onAnimationEnd(drawable: Drawable?) {
                                animation.start()
                            }
                        }
                    )
                    animation.start()
                }
            }
        },
        modifier = modifier,
        onRelease = { imageView ->
            (imageView.drawable as? AnimatedVectorDrawable)?.apply {
                clearAnimationCallbacks()
                stop()
            }
        },
    )
}

@Preview(name = "Light")
@Composable
private fun PermissionContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        PermissionPreviewContent(
            PermissionState.PermissionRequired(
                launchBarcodeFileSelectionRequest = false,
                launchCameraPermissionRequest = false,
            )
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun PermissionContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        PermissionPreviewContent(
            PermissionState.PermissionRequired(
                launchBarcodeFileSelectionRequest = false,
                launchCameraPermissionRequest = false,
            )
        )
    }
}

@Preview(name = "Dark, loading")
@Composable
private fun PermissionContentDarkLoadingPreview() {
    CardholderTheme(darkTheme = true) { PermissionPreviewContent(PermissionState.Loading) }
}

@Composable
private fun PermissionPreviewContent(state: PermissionState) {
    PermissionContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onScanBarcodeFileClick = {},
        onGrantClick = {},
    )
}
