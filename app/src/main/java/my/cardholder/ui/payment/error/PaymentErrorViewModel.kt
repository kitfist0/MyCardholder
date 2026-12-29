package my.cardholder.ui.payment.error

import androidx.lifecycle.SavedStateHandle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.PaymentErrorRoute
import my.cardholder.ui.navigation.requireArgument
import my.cardholder.util.Text

@HiltViewModel
class PaymentErrorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : BaseViewModel() {

    val state = MutableStateFlow(
        PaymentErrorState(
            errorMessageText = Text.Simple(
                text = savedStateHandle.requireArgument(PaymentErrorRoute::errorText)
            )
        )
    ).asStateFlow()

    fun onPaymentErrorFabClicked() {
        navigateUp()
    }
}
