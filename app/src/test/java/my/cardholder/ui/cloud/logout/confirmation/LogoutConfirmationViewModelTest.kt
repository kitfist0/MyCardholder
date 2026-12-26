package my.cardholder.ui.cloud.logout.confirmation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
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
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LogoutConfirmationViewModelTest {

    private companion object {
        const val ACCOUNT_NAME = "user@example.com"
    }

    private val googleCloudSignInAssistant = mockk<CloudSignInAssistant>()
    private val yandexCloudSignInAssistant = mockk<CloudSignInAssistant>()
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        coEvery { googleCloudSignInAssistant.signOut() } returns Result.success(Unit)
        coEvery { yandexCloudSignInAssistant.signOut() } returns Result.success(Unit)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains account name`() = runTest {
        val viewModel = createViewModel(CloudProvider.GOOGLE)

        viewModel.state.test {
            assertEquals(ACCOUNT_NAME, awaitItem().accountName)
        }
    }

    @Test
    fun `logging out of google pauses sync and navigates to settings`() = runTest {
        val viewModel = createViewModel(CloudProvider.GOOGLE)

        viewModel.baseEvents.test {
            viewModel.onLogoutButtonClicked()

            assertEquals(
                BaseEvent.Navigate(LogoutConfirmationDialogDirections.fromLogoutConfirmationToSettings()),
                awaitItem()
            )
        }
        coVerify { googleCloudSignInAssistant.signOut() }
        coVerify(exactly = 0) { yandexCloudSignInAssistant.signOut() }
        coVerify { settingsRepository.setCloudSyncEnabled(false) }
    }

    @Test
    fun `logging out of yandex signs out of yandex`() = runTest {
        val viewModel = createViewModel(CloudProvider.YANDEX)

        viewModel.baseEvents.test {
            viewModel.onLogoutButtonClicked()

            assertEquals(
                BaseEvent.Navigate(LogoutConfirmationDialogDirections.fromLogoutConfirmationToSettings()),
                awaitItem()
            )
        }
        coVerify { yandexCloudSignInAssistant.signOut() }
        coVerify(exactly = 0) { googleCloudSignInAssistant.signOut() }
    }

    @Test
    fun `failed logout shows error and keeps sync enabled`() = runTest {
        coEvery { googleCloudSignInAssistant.signOut() } returns Result.failure(IllegalStateException("No network"))
        val viewModel = createViewModel(CloudProvider.GOOGLE)

        viewModel.baseEvents.test {
            viewModel.onLogoutButtonClicked()

            assertEquals(BaseEvent.ToastMessage(Text.Simple("ERROR: No network")), awaitItem())
            expectNoEvents()
        }
        coVerify(exactly = 0) { settingsRepository.setCloudSyncEnabled(any()) }
    }

    private fun createViewModel(cloudProvider: CloudProvider): LogoutConfirmationViewModel {
        every { settingsRepository.cloudProvider } returns flowOf(cloudProvider)
        return LogoutConfirmationViewModel(
            googleCloudSignInAssistant,
            yandexCloudSignInAssistant,
            settingsRepository,
            SavedStateHandle(mapOf("account_name" to ACCOUNT_NAME)),
        )
    }
}
