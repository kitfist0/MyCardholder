package my.cardholder.ui.payment.details

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.util.Text
import my.cardholder.util.ext.asString

@Composable
fun PaymentDetailsScreen(
    viewModel: PaymentDetailsViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PaymentDetailsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkFabClicked,
    )
}

@Composable
private fun PaymentDetailsContent(
    state: PaymentDetailsState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Equal space above and below the title keeps it in the middle of the screen
            Column(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(R.drawable.ic_payment_success),
                    contentDescription = null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(100.dp),
                    contentScale = ContentScale.Fit,
                )
                Text(
                    text = stringResource(R.string.payment_details_title),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = state.messageText.asString(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 16.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }
            ExtendedFloatingActionButton(
                onClick = onOkClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp),
            ) {
                Text(
                    text = stringResource(android.R.string.ok),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PaymentDetailsContentLightPreview() {
    CardholderTheme(darkTheme = false) { PaymentDetailsPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun PaymentDetailsContentDarkPreview() {
    CardholderTheme(darkTheme = true) { PaymentDetailsPreviewContent() }
}

@Composable
private fun PaymentDetailsPreviewContent() {
    PaymentDetailsContent(
        state = PaymentDetailsState(
            messageText = Text.Resource(R.string.payment_details_message_about_monthly_sub_text),
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
