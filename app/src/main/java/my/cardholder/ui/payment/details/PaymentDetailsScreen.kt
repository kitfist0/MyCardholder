package my.cardholder.ui.payment.details

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.payment.PaymentResultContent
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
    PaymentResultContent(
        imageRes = R.drawable.ic_payment_success,
        title = stringResource(R.string.payment_details_title),
        message = state.messageText.asString(),
        buttonText = stringResource(android.R.string.ok),
        snackbarHostState = snackbarHostState,
        onButtonClick = onOkClick,
    )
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
