package my.cardholder.ui.card.logo

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.BuildConfig
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardLogoViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains sample links of store page and app logo`() {
        val viewModel = CardLogoViewModel()

        assertEquals(
            CardLogoState(
                websiteIconLink = BuildConfig.WEB_PAGE_STORE,
                imageLogoLink = BuildConfig.APP_LOGO_LINK,
            ),
            viewModel.state.value,
        )
    }

    @Test
    fun `ok click closes screen`() = runTest {
        val viewModel = CardLogoViewModel()

        viewModel.baseEvents.test {
            viewModel.onOkButtonClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
        }
    }
}
