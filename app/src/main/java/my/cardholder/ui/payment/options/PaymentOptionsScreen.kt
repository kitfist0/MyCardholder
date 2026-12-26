package my.cardholder.ui.payment.options

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.PaymentOption
import my.cardholder.data.model.PaymentOption.Companion.getTitleStringRes
import my.cardholder.theme.CardholderTheme
import my.cardholder.util.ext.stringResourceWithStyledArg

@Composable
fun PaymentOptionsScreen(
    viewModel: PaymentOptionsViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PaymentOptionsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onPaymentOptionClick = viewModel::onPaymentOptionClicked,
        onPolicyClick = viewModel::onPolicyButtonClicked,
        onSubscribeClick = viewModel::onSubscribeFabClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentOptionsContent(
    state: PaymentOptionsState,
    snackbarHostState: SnackbarHostState,
    onPaymentOptionClick: (PaymentOption) -> Unit,
    onPolicyClick: () -> Unit,
    onSubscribeClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.payment_options_toolbar_title)) })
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
                state.paymentOptionStates.forEach { paymentOptionState ->
                    PaymentOptionCard(
                        paymentOptionState = paymentOptionState,
                        enabled = !state.isLoading,
                        onClick = { onPaymentOptionClick(paymentOptionState.paymentOption) },
                    )
                }
            }
            if (!state.isLoading) {
                TextButton(
                    onClick = onPolicyClick,
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = stringResource(R.string.terms_and_policy),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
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
            // The button's place is kept while loading, so the progress stays where it was
            Box(
                modifier = Modifier
                    .padding(32.dp)
                    .height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (!state.isLoading) {
                    ExtendedFloatingActionButton(onClick = onSubscribeClick) {
                        Text(stringResource(R.string.payment_options_fab_text))
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    paymentOptionState: PaymentOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        enabled = enabled,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResourceWithStyledArg(
                    resId = paymentOptionState.paymentOption.getTitleStringRes(),
                    arg = paymentOptionState.costOfPayment,
                    style = SpanStyle(color = MaterialTheme.colorScheme.tertiary),
                    styleUntilEnd = true,
                ),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (paymentOptionState.isSelected) {
                Spacer(Modifier.width(16.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_done),
                    contentDescription = null,
                    // As colorControlNormal the icon is tinted with
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PaymentOptionsContentLightPreview() {
    CardholderTheme(darkTheme = false) { PaymentOptionsPreviewContent(isLoading = false) }
}

@Preview(name = "Dark, loading")
@Composable
private fun PaymentOptionsContentDarkLoadingPreview() {
    CardholderTheme(darkTheme = true) { PaymentOptionsPreviewContent(isLoading = true) }
}

@Composable
private fun PaymentOptionsPreviewContent(isLoading: Boolean) {
    PaymentOptionsContent(
        state = PaymentOptionsState(
            paymentOptionStates = listOf(
                PaymentOptionState(PaymentOption.ANNUAL, costOfPayment = "$15", isSelected = false),
                PaymentOptionState(PaymentOption.MONTHLY, costOfPayment = "$2", isSelected = true),
                PaymentOptionState(PaymentOption.LIFETIME, costOfPayment = "$49", isSelected = false),
            ),
            isLoading = isLoading,
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onPaymentOptionClick = {},
        onPolicyClick = {},
        onSubscribeClick = {},
    )
}
