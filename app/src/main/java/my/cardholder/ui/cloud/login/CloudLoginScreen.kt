package my.cardholder.ui.cloud.login

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.Flow
import my.cardholder.R
import my.cardholder.data.model.CloudProvider
import my.cardholder.data.model.CloudProvider.Companion.getDrawableRes
import my.cardholder.theme.CardholderTheme

@Composable
fun CloudLoginScreen(
    viewModel: CloudLoginViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginIntentsLauncher(
        loginIntents = viewModel.loginIntents,
        onResult = viewModel::onLoginRequestResult,
    )
    CloudLoginContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onCloudProviderClick = viewModel::onCloudProviderClicked,
        onLoginClick = viewModel::onLoginFabClicked,
    )
}

/** Starts the sign in activity of the cloud for every intent of [loginIntents] */
@Composable
private fun LoginIntentsLauncher(
    loginIntents: Flow<Intent>,
    onResult: (ActivityResult) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = onResult,
    )
    LaunchedEffect(loginIntents) {
        loginIntents.collect { launcher.launch(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CloudLoginContent(
    state: CloudLoginState,
    snackbarHostState: SnackbarHostState,
    onCloudProviderClick: (CloudProvider) -> Unit,
    onLoginClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.cloud_login_toolbar_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.alpha(if (state.isLoading) 0.5f else 1f)) {
                state.cloudProviderStates.forEach { cloudProviderState ->
                    CloudProviderCard(
                        cloudProviderState = cloudProviderState,
                        enabled = !state.isLoading,
                        onClick = { onCloudProviderClick(cloudProviderState.cloudProvider) },
                    )
                }
            }
            Text(
                text = stringResource(R.string.cloud_login_help_text),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(80.dp))
                }
            }
            // The overload with icon and text slots hides the text from accessibility services
            ExtendedFloatingActionButton(
                onClick = onLoginClick,
                modifier = Modifier.padding(32.dp),
            ) {
                Icon(painterResource(R.drawable.ic_login), contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.cloud_login_fab_text))
            }
        }
    }
}

@Composable
private fun CloudProviderCard(
    cloudProviderState: CloudProviderState,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = if (cloudProviderState.isAvailable) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (cloudProviderState.isAvailable) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        enabled = enabled,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The cloud logos keep their own colors
            Image(
                painter = painterResource(cloudProviderState.cloudProvider.getDrawableRes()),
                contentDescription = null,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = cloudProviderState.cloudProvider.cloudName,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (cloudProviderState.isAvailable) {
                // The check moves between the cards, so it fades and scales in and out
                AnimatedVisibility(
                    visible = cloudProviderState.isSelected,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                ) {
                    EndIcon(
                        R.drawable.ic_done,
                        // As colorControlNormal the icon is tinted with
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                EndIcon(R.drawable.ic_error, tint = contentColor)
            }
        }
    }
}

@Composable
private fun EndIcon(iconRes: Int, tint: Color) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        modifier = Modifier.padding(start = 16.dp),
        tint = tint,
    )
}

@Preview(name = "Light")
@Composable
private fun CloudLoginContentLightPreview() {
    CardholderTheme(darkTheme = false) { CloudLoginPreviewContent(isLoading = false, isGoogleAvailable = true) }
}

@Preview(name = "Dark, loading, no Google services")
@Composable
private fun CloudLoginContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CloudLoginPreviewContent(isLoading = true, isGoogleAvailable = false) }
}

@Composable
private fun CloudLoginPreviewContent(isLoading: Boolean, isGoogleAvailable: Boolean) {
    CloudLoginContent(
        state = CloudLoginState(
            cloudProviderStates = listOf(
                CloudProviderState(CloudProvider.GOOGLE, isSelected = isGoogleAvailable, isAvailable = isGoogleAvailable),
                CloudProviderState(CloudProvider.YANDEX, isSelected = !isGoogleAvailable, isAvailable = true),
            ),
            isLoading = isLoading,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onCloudProviderClick = {},
        onLoginClick = {},
    )
}
