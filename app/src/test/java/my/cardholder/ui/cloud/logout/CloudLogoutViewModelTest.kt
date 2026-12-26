package my.cardholder.ui.cloud.logout

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.cloud.CloudSignInAssistant
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.CloudProvider
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CloudLogoutViewModelTest {

    private companion object {
        const val GOOGLE_ACCOUNT_NAME = "user@example.com"
        const val YANDEX_ACCOUNT_NAME = "user@yandex.ru"
    }

    private val googleCloudSignInAssistant = mockk<CloudSignInAssistant> {
        every { signedInAccountName } returns GOOGLE_ACCOUNT_NAME
    }
    private val yandexCloudSignInAssistant = mockk<CloudSignInAssistant> {
        every { signedInAccountName } returns YANDEX_ACCOUNT_NAME
    }
    private val settingsRepository = mockk<SettingsRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains google provider and account`() = runTest {
        val viewModel = createViewModel(CloudProvider.GOOGLE)

        assertEquals(
            CloudLogoutState.Default(CloudProvider.GOOGLE, GOOGLE_ACCOUNT_NAME),
            viewModel.state.value,
        )
    }

    @Test
    fun `state contains yandex provider and account`() = runTest {
        val viewModel = createViewModel(CloudProvider.YANDEX)

        assertEquals(
            CloudLogoutState.Default(CloudProvider.YANDEX, YANDEX_ACCOUNT_NAME),
            viewModel.state.value,
        )
    }

    @Test
    fun `account name is empty when it is unknown`() = runTest {
        every { googleCloudSignInAssistant.signedInAccountName } returns null

        val viewModel = createViewModel(CloudProvider.GOOGLE)

        assertEquals(CloudLogoutState.Default(CloudProvider.GOOGLE, ""), viewModel.state.value)
    }

    @Test
    fun `clicking logout opens confirmation with account name`() = runTest {
        val viewModel = createViewModel(CloudProvider.YANDEX)

        viewModel.baseEvents.test {
            viewModel.onLogoutFabClicked()

            assertEquals(
                BaseEvent.Navigate(
                    CloudLogoutFragmentDirections.fromCloudLogoutToLogoutConfirmation(YANDEX_ACCOUNT_NAME)
                ),
                awaitItem(),
            )
        }
    }

    private fun createViewModel(cloudProvider: CloudProvider): CloudLogoutViewModel {
        every { settingsRepository.cloudProvider } returns flowOf(cloudProvider)
        return CloudLogoutViewModel(
            googleCloudSignInAssistant = googleCloudSignInAssistant,
            yandexCloudSignInAssistant = yandexCloudSignInAssistant,
            settingsRepository = settingsRepository,
        )
    }
}
