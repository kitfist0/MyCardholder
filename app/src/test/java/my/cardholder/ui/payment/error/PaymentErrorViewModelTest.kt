package my.cardholder.ui.payment.error

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.ui.base.BaseEvent
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentErrorViewModelTest {

    private lateinit var viewModel: PaymentErrorViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = PaymentErrorViewModel(SavedStateHandle(mapOf("error_text" to "Card declined")))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains error text from arguments`() = runTest {
        viewModel.state.test {
            assertEquals(Text.Simple("Card declined"), awaitItem().errorMessageText)
        }
    }

    @Test
    fun `clicking got it button closes screen`() = runTest {
        viewModel.baseEvents.test {
            viewModel.onPaymentErrorFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
        }
    }
}
