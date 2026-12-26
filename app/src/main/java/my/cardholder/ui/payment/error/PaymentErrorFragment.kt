package my.cardholder.ui.payment.error

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class PaymentErrorFragment : BaseComposeFragment() {

    override val viewModel: PaymentErrorViewModel by viewModels()

    @Composable
    override fun Screen() {
        PaymentErrorScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
