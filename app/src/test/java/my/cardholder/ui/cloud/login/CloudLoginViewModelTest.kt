package my.cardholder.ui.cloud.login

import android.content.Intent
import androidx.activity.result.ActivityResult
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.cloud.CloudSignInAssistant
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.CloudProvider
import my.cardholder.ui.base.BaseEvent
import my.cardholder.util.GmsAvailabilityChecker
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CloudLoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val cloudProvider = MutableStateFlow(CloudProvider.GOOGLE)
    private val googleSignInIntent = mockk<Intent>()
    private val yandexSignInIntent = mockk<Intent>()
    private val activityResult = mockk<ActivityResult>()

    private val gmsAvailabilityChecker = mockk<GmsAvailabilityChecker> {
        every { isAvailable } returns true
    }
    private val googleCloudSignInAssistant = mockk<CloudSignInAssistant> {
        every { signInIntent } returns googleSignInIntent
    }
    private val yandexCloudSignInAssistant = mockk<CloudSignInAssistant> {
        every { signInIntent } returns yandexSignInIntent
    }
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true) {
        every { cloudProvider } returns this@CloudLoginViewModelTest.cloudProvider
        coEvery { setCloudProvider(any()) } coAnswers {
            this@CloudLoginViewModelTest.cloudProvider.value = firstArg()
            mockk(relaxed = true)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state has saved provider selected`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(listOf(CloudProvider.GOOGLE), state.selectedProviders())
        assertTrue(state.cloudProviderStates.all { it.isAvailable })
    }

    @Test
    fun `without google services yandex is selected and google is unavailable`() = runTest(testDispatcher) {
        every { gmsAvailabilityChecker.isAvailable } returns false

        val viewModel = createViewModel()

        val state = viewModel.state.value
        assertEquals(listOf(CloudProvider.YANDEX), state.selectedProviders())
        assertFalse(state.cloudProviderStates.first { it.cloudProvider == CloudProvider.GOOGLE }.isAvailable)
    }

    @Test
    fun `clicking provider selects it`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.onCloudProviderClicked(CloudProvider.YANDEX)
        advanceUntilIdle()

        assertEquals(listOf(CloudProvider.YANDEX), viewModel.state.value.selectedProviders())
    }

    @Test
    fun `login keeps providers while loading and sends sign in intent of selected provider`() =
        runTest(testDispatcher) {
            val viewModel = createViewModel()
            viewModel.onCloudProviderClicked(CloudProvider.YANDEX)
            advanceUntilIdle()

            viewModel.loginIntents.test {
                viewModel.onLoginFabClicked()

                assertTrue(viewModel.state.value.isLoading)
                assertEquals(listOf(CloudProvider.YANDEX), viewModel.state.value.selectedProviders())
                assertSame(yandexSignInIntent, awaitItem())
            }
        }

    @Test
    fun `successful sign in enables sync and navigates up`() = runTest(testDispatcher) {
        coEvery { googleCloudSignInAssistant.onSignInResult(activityResult) } returns Result.success(Unit)
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onLoginRequestResult(activityResult)

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { settingsRepository.setCloudSyncEnabled(true) }
        }
    }

    @Test
    fun `failed sign in shows error and stops loading`() = runTest(testDispatcher) {
        coEvery { googleCloudSignInAssistant.onSignInResult(activityResult) } returns
            Result.failure(IllegalStateException("Canceled"))
        val viewModel = createViewModel()
        viewModel.onLoginFabClicked()

        viewModel.baseEvents.test {
            viewModel.onLoginRequestResult(activityResult)

            assertEquals(BaseEvent.ToastMessage(Text.Simple("ERROR: Canceled")), awaitItem())
            assertFalse(viewModel.state.value.isLoading)
            coVerify(exactly = 0) { settingsRepository.setCloudSyncEnabled(any()) }
        }
    }

    private fun TestScope.createViewModel(): CloudLoginViewModel {
        val viewModel = CloudLoginViewModel(
            gmsAvailabilityChecker = gmsAvailabilityChecker,
            googleCloudSignInAssistant = googleCloudSignInAssistant,
            yandexCloudSignInAssistant = yandexCloudSignInAssistant,
            settingsRepository = settingsRepository,
        )
        advanceUntilIdle()
        return viewModel
    }

    private fun CloudLoginState.selectedProviders() =
        cloudProviderStates.filter { it.isSelected }.map { it.cloudProvider }
}
