package my.cardholder.ui.payment.details

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.R
import my.cardholder.data.PaymentRepository
import my.cardholder.data.model.PaymentOption
import my.cardholder.ui.base.BaseEvent
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentDetailsViewModelTest {

    private val paymentRepository = mockk<PaymentRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `message describes annual subscription`() = runTest {
        assertMessage(PaymentOption.ANNUAL, Text.Resource(R.string.payment_details_message_about_annual_sub_text))
    }

    @Test
    fun `message describes monthly subscription`() = runTest {
        assertMessage(PaymentOption.MONTHLY, Text.Resource(R.string.payment_details_message_about_monthly_sub_text))
    }

    @Test
    fun `message describes lifetime purchase`() = runTest {
        assertMessage(PaymentOption.LIFETIME, Text.Resource(R.string.payment_details_message_about_lifetime_sub_text))
    }

    @Test
    fun `message is empty without valid payment`() = runTest {
        assertMessage(null, Text.Simple(""))
    }

    @Test
    fun `clicking ok button closes screen`() = runTest {
        every { paymentRepository.validPaymentOption } returns PaymentOption.MONTHLY
        val viewModel = PaymentDetailsViewModel(paymentRepository)

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
        }
    }

    private suspend fun assertMessage(paymentOption: PaymentOption?, expectedMessage: Text) {
        every { paymentRepository.validPaymentOption } returns paymentOption
        val viewModel = PaymentDetailsViewModel(paymentRepository)

        viewModel.state.test {
            assertEquals(expectedMessage, awaitItem().messageText)
        }
    }
}
