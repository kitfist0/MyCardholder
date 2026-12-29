package my.cardholder.ui.info

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.BuildConfig
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.SpecsRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InfoViewModelTest {

    private lateinit var viewModel: InfoViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = InfoViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `dialog title contains app name, version and store name`() = runTest {
        viewModel.dialogTitle.test {
            val title = awaitItem()
            assertTrue(title.startsWith("${BuildConfig.APP_NAME} ${BuildConfig.VERSION_NAME}\n"))
            assertTrue(title.contains(BuildConfig.APP_STORE_NAME))
        }
    }

    @Test
    fun `clicking supported formats button navigates to specs`() = runTest {
        viewModel.baseEvents.test {
            viewModel.onSupportedFormatsButtonClicked()

            assertEquals(BaseEvent.Navigate(SpecsRoute), awaitItem())
        }
    }

    @Test
    fun `clicking privacy policy button opens policy web page`() = runTest {
        viewModel.baseEvents.test {
            viewModel.onPrivacyPolicyButtonClicked()

            assertEquals(BaseEvent.StartActivity.ActionView(BuildConfig.WEB_PAGE_POLICY), awaitItem())
        }
    }

    @Test
    fun `clicking source code button opens repository web page`() = runTest {
        viewModel.baseEvents.test {
            viewModel.onSourceCodeButtonClicked()

            assertEquals(BaseEvent.StartActivity.ActionView(BuildConfig.WEB_PAGE_REPO), awaitItem())
        }
    }

    @Test
    fun `clicking copyright button opens license web page`() = runTest {
        viewModel.baseEvents.test {
            viewModel.onCopyrightButtonClicked()

            assertEquals(BaseEvent.StartActivity.ActionView(BuildConfig.WEB_PAGE_LICENSE), awaitItem())
        }
    }
}
