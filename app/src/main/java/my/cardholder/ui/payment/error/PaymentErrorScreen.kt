package my.cardholder.ui.payment.error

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
fun PaymentErrorScreen(
    viewModel: PaymentErrorViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PaymentErrorContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onGotItClick = viewModel::onPaymentErrorFabClicked,
    )
}

@Composable
private fun PaymentErrorContent(
    state: PaymentErrorState,
    snackbarHostState: SnackbarHostState,
    onGotItClick: () -> Unit,
) {
    PaymentResultContent(
        imageRes = R.drawable.ic_payment_error,
        title = stringResource(R.string.payment_error_title),
        message = state.errorMessageText.asString(),
        buttonText = stringResource(R.string.payment_error_fab_text),
        snackbarHostState = snackbarHostState,
        onButtonClick = onGotItClick,
    )
}

@Preview(name = "Light")
@Composable
private fun PaymentErrorContentLightPreview() {
    CardholderTheme(darkTheme = false) { PaymentErrorPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun PaymentErrorContentDarkPreview() {
    CardholderTheme(darkTheme = true) { PaymentErrorPreviewContent() }
}

@Composable
private fun PaymentErrorPreviewContent() {
    PaymentErrorContent(
        state = PaymentErrorState(
            errorMessageText = Text.Resource(R.string.payment_error_unknown_error_message_text),
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onGotItClick = {},
    )
}
