package my.cardholder.ui.payment.options

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import my.cardholder.BuildConfig
import my.cardholder.data.model.PaymentOption
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.PaymentDetailsRoute
import my.cardholder.ui.navigation.PaymentErrorRoute

@HiltViewModel
class PaymentOptionsViewModel @Inject constructor() : BaseViewModel() {

    private val _state = MutableStateFlow(PaymentOptionsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Simulate loading payment options
            delay(1.seconds)
            _state.value = PaymentOptionsState(
                paymentOptionStates = buildPaymentOptionStates(selectedOption = PaymentOption.MONTHLY),
                isLoading = false,
            )
        }
    }

    fun onPaymentOptionClicked(paymentOption: PaymentOption) {
        _state.update { it.copy(paymentOptionStates = buildPaymentOptionStates(selectedOption = paymentOption)) }
    }

    fun onPolicyButtonClicked() {
        startActivityToOpenWebPage(BuildConfig.WEB_PAGE_POLICY)
    }

    fun onSubscribeFabClicked() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            delay(1.seconds)
            _state.update { it.copy(isLoading = false) }
            navigate(
                if (Random.nextBoolean()) {
                    PaymentErrorRoute("Unknown error text")
                } else {
                    PaymentDetailsRoute
                }
            )
        }
    }

    private fun buildPaymentOptionStates(selectedOption: PaymentOption): List<PaymentOptionState> {
        return PaymentOption.entries.map {
            PaymentOptionState(
                paymentOption = it,
                costOfPayment = when (it) {
                    PaymentOption.ANNUAL -> "$15"
                    PaymentOption.MONTHLY -> "$2"
                    PaymentOption.LIFETIME -> "$49"
                },
                isSelected = it == selectedOption,
            )
        }
    }
}
