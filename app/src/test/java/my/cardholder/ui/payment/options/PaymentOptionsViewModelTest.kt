package my.cardholder.ui.payment.options

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.BuildConfig
import my.cardholder.data.model.PaymentOption
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.PaymentDetailsRoute
import my.cardholder.ui.navigation.PaymentErrorRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentOptionsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `options are loading at first`() = runTest(testDispatcher) {
        val viewModel = PaymentOptionsViewModel()

        assertTrue(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.paymentOptionStates.isEmpty())
    }

    @Test
    fun `loaded options have monthly subscription selected`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(PaymentOption.entries, state.paymentOptionStates.map { it.paymentOption })
        assertEquals(listOf(PaymentOption.MONTHLY), state.selectedOptions())
    }

    @Test
    fun `clicking option selects only it`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onPaymentOptionClicked(PaymentOption.LIFETIME)

        assertEquals(listOf(PaymentOption.LIFETIME), viewModel.state.value.selectedOptions())
    }

    @Test
    fun `subscribing keeps options while loading and opens result screen`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()
        viewModel.onPaymentOptionClicked(PaymentOption.ANNUAL)

        viewModel.baseEvents.test {
            viewModel.onSubscribeFabClicked()

            assertTrue(viewModel.state.value.isLoading)
            assertEquals(listOf(PaymentOption.ANNUAL), viewModel.state.value.selectedOptions())

            val event = awaitItem() as BaseEvent.Navigate
            assertTrue(
                event.route == PaymentDetailsRoute ||
                    event.route == PaymentErrorRoute("Unknown error text")
            )
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `clicking policy button opens policy web page`() = runTest(testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.baseEvents.test {
            viewModel.onPolicyButtonClicked()

            assertEquals(BaseEvent.StartActivity.ActionView(BuildConfig.WEB_PAGE_POLICY), awaitItem())
        }
    }

    private fun TestScope.loadedViewModel(): PaymentOptionsViewModel {
        val viewModel = PaymentOptionsViewModel()
        advanceUntilIdle()
        return viewModel
    }

    private fun PaymentOptionsState.selectedOptions() =
        paymentOptionStates.filter { it.isSelected }.map { it.paymentOption }
}
