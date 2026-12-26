package my.cardholder.ui.payment.options

import my.cardholder.data.model.PaymentOption

data class PaymentOptionState(
    val paymentOption: PaymentOption,
    val costOfPayment: String,
    val isSelected: Boolean,
)

/** The options stay shown while loading, as they were chosen before */
data class PaymentOptionsState(
    val paymentOptionStates: List<PaymentOptionState> = emptyList(),
    val isLoading: Boolean = true,
)
