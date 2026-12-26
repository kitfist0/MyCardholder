package my.cardholder.ui.payment.details

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class PaymentDetailsFragment : BaseComposeFragment() {

    override val viewModel: PaymentDetailsViewModel by viewModels()

    @Composable
    override fun Screen() {
        PaymentDetailsScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
