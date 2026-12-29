package my.cardholder.ui.permission

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.BuildConfig
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.data.ScanResultRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.ScanResult
import my.cardholder.data.model.SupportedFormat
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.util.CameraPermissionHelper
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PermissionViewModelTest {

    private companion object {
        const val CARD_ID = 7L
        const val NEW_CARD_ID = 9L
        const val IMAGE_URI = "content://media/image/1"
        const val CONTENT = "123456"
        val FORMAT = SupportedFormat.EAN_13
    }

    private val fileScanResults = Channel<ScanResult>(Channel.UNLIMITED)

    private val cameraPermissionHelper = mockk<CameraPermissionHelper> {
        every { isPermissionGranted() } returns false
    }
    private val cardRepository = mockk<CardRepository>(relaxed = true) {
        coEvery { insertNewCard(content = CONTENT, format = FORMAT, color = null) } returns NEW_CARD_ID
    }
    private val scanResultRepository = mockk<ScanResultRepository>(relaxed = true) {
        every { fileScanResult } returns fileScanResults.receiveAsFlow()
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state is loading until permission is checked`() = runTest {
        val viewModel = createViewModel()

        assertEquals(PermissionState.Loading, viewModel.state.value)
    }

    @Test
    fun `resuming without permission shows rationale without request`() = runTest {
        val viewModel = createViewModel()

        viewModel.onResume()

        assertEquals(permissionRequired(), viewModel.state.value)
    }

    @Test
    fun `resuming with permission opens camera scan`() = runTest {
        every { cameraPermissionHelper.isPermissionGranted() } returns true
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onResume()

            assertEquals(BaseEvent.Navigate(CardScanRoute(), popUpTo = CardListRoute::class), awaitItem())
        }
    }

    @Test
    fun `resuming with permission for existing card opens camera scan for it`() = runTest {
        every { cameraPermissionHelper.isPermissionGranted() } returns true
        val viewModel = createViewModel(CARD_ID)

        viewModel.baseEvents.test {
            viewModel.onResume()

            assertEquals(
                BaseEvent.Navigate(CardScanRoute(CARD_ID), popUpTo = PermissionRoute::class, isPopUpToInclusive = true),
                awaitItem(),
            )
        }
    }

    @Test
    fun `grant click requests permission once`() = runTest {
        val viewModel = createViewModel()

        viewModel.onGrantFabClicked()
        assertEquals(permissionRequired(launchCamera = true), viewModel.state.value)

        viewModel.onCameraPermissionRequestLaunched()
        assertEquals(permissionRequired(), viewModel.state.value)
    }

    @Test
    fun `scan file click opens file selection once`() = runTest {
        val viewModel = createViewModel()

        viewModel.onScanBarcodeFileButtonClicked()
        assertEquals(permissionRequired(launchFileSelection = true), viewModel.state.value)

        viewModel.onBarcodeFileSelectionRequestLaunched()
        assertEquals(permissionRequired(), viewModel.state.value)
    }

    @Test
    fun `selected file is scanned`() = runTest {
        val viewModel = createViewModel()

        viewModel.onBarcodeFileSelectionRequestResult(IMAGE_URI)

        coVerify { scanResultRepository.scan(IMAGE_URI) }
    }

    @Test
    fun `canceled file selection scans nothing`() = runTest {
        val viewModel = createViewModel()

        viewModel.onBarcodeFileSelectionRequestResult(null)

        coVerify(exactly = 0) { scanResultRepository.scan(any<String>()) }
    }

    @Test
    fun `barcode found in file adds new card and opens it`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            fileScanResults.send(ScanResult.Success(CONTENT, FORMAT))

            assertEquals(
                BaseEvent.Navigate(CardDisplayRoute(NEW_CARD_ID), popUpTo = CardListRoute::class),
                awaitItem(),
            )
        }
    }

    @Test
    fun `barcode found in file for existing card updates it and opens its editing`() = runTest {
        val viewModel = createViewModel(CARD_ID)

        viewModel.baseEvents.test {
            fileScanResults.send(ScanResult.Success(CONTENT, FORMAT))

            assertEquals(
                BaseEvent.Navigate(CardEditRoute(CARD_ID), popUpTo = CardEditRoute::class, isPopUpToInclusive = true),
                awaitItem(),
            )
            coVerify { cardRepository.updateCardContentAndFormat(CARD_ID, CONTENT, FORMAT) }
            coVerify(exactly = 0) { cardRepository.insertNewCard(content = any(), format = any(), color = any()) }
        }
    }

    @Test
    fun `no barcode in file shows message`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            fileScanResults.send(ScanResult.Nothing)

            assertEquals(
                BaseEvent.SnackMessage(Text.Resource(R.string.snack_message_barcode_not_found)),
                awaitItem(),
            )
        }
    }

    @Test
    fun `denied permission with never ask again opens app details`() = runTest {
        every { cameraPermissionHelper.isNeverAskAgainChecked(false) } returns true
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onCameraPermissionRequestResult(isGranted = false, shouldShowRationale = false)

            assertEquals(BaseEvent.StartActivity.AppDetails(BuildConfig.APPLICATION_ID), awaitItem())
        }
    }

    @Test
    fun `denied permission that can be asked again opens nothing`() = runTest {
        every { cameraPermissionHelper.isNeverAskAgainChecked(true) } returns false
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onCameraPermissionRequestResult(isGranted = false, shouldShowRationale = true)

            expectNoEvents()
        }
    }

    private fun createViewModel(cardId: Long = Card.NEW_CARD_ID) = PermissionViewModel(
        savedStateHandle = SavedStateHandle(mapOf("cardId" to cardId)),
        cameraPermissionHelper = cameraPermissionHelper,
        cardRepository = cardRepository,
        scanResultRepository = scanResultRepository,
    )

    private fun permissionRequired(
        launchFileSelection: Boolean = false,
        launchCamera: Boolean = false,
    ) = PermissionState.PermissionRequired(
        launchBarcodeFileSelectionRequest = launchFileSelection,
        launchCameraPermissionRequest = launchCamera,
    )
}
