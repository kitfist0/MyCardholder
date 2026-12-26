package my.cardholder.ui.cloud.logout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.CloudProvider
import my.cardholder.data.model.CloudProvider.Companion.getDrawableRes
import my.cardholder.theme.CardholderTheme

@Composable
fun CloudLogoutScreen(
    viewModel: CloudLogoutViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CloudLogoutContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onLogoutClick = viewModel::onLogoutFabClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CloudLogoutContent(
    state: CloudLogoutState,
    snackbarHostState: SnackbarHostState,
    onLogoutClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.cloud_logout_toolbar_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The account is read in a moment, so while loading the cards are not shown
            if (state is CloudLogoutState.Default) {
                InfoCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                    // The cloud logos keep their own colors
                    Image(
                        painter = painterResource(state.selectedCloudProvider.getDrawableRes()),
                        contentDescription = null,
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = state.selectedCloudProvider.cloudName,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.width(16.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_done),
                        contentDescription = null,
                        // As colorControlNormal the icon is tinted with
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                InfoCard(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    Text(
                        text = state.accountName,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Text(
                text = stringResource(R.string.cloud_logout_help_text),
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
                if (state is CloudLogoutState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(80.dp))
                }
            }
            // The overload with icon and text slots hides the text from accessibility services
            ExtendedFloatingActionButton(
                onClick = onLogoutClick,
                modifier = Modifier.padding(32.dp),
            ) {
                Icon(painterResource(R.drawable.ic_logout), contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.cloud_logout_fab_text))
            }
        }
    }
}

@Composable
private fun InfoCard(
    containerColor: Color,
    content: @Composable RowScope.() -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Preview(name = "Light")
@Composable
private fun CloudLogoutContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CloudLogoutPreviewContent(
            CloudLogoutState.Default(CloudProvider.GOOGLE, accountName = "user@example.com")
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun CloudLogoutContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CloudLogoutPreviewContent(
            CloudLogoutState.Default(CloudProvider.YANDEX, accountName = "user@yandex.ru")
        )
    }
}

@Preview(name = "Dark, loading")
@Composable
private fun CloudLogoutContentDarkLoadingPreview() {
    CardholderTheme(darkTheme = true) { CloudLogoutPreviewContent(CloudLogoutState.Loading) }
}

@Composable
private fun CloudLogoutPreviewContent(state: CloudLogoutState) {
    CloudLogoutContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onLogoutClick = {},
    )
}
