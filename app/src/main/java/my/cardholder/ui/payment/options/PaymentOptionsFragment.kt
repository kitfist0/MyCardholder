package my.cardholder.ui.payment.options

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class PaymentOptionsFragment : BaseComposeFragment() {

    override val viewModel: PaymentOptionsViewModel by viewModels()

    @Composable
    override fun Screen() {
        PaymentOptionsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
