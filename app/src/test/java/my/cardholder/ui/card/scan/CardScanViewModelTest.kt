package my.cardholder.ui.card.scan

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.data.CardRepository
import my.cardholder.data.ScanResultRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.ScanResult
import my.cardholder.data.model.SupportedFormat
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CardCropRoute
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardEditRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CardScanRoute
import my.cardholder.ui.navigation.PermissionRoute
import my.cardholder.util.CameraPermissionHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardScanViewModelTest {

    private companion object {
        const val CARD_ID = 4L
        const val NEW_CARD_ID = 15L
        const val IMAGE_URI = "content://images/2"
    }

    private val cameraPermissionHelper = mockk<CameraPermissionHelper>()
    private val cardRepository = mockk<CardRepository>(relaxed = true)
    private val scanResultRepository = mockk<ScanResultRepository>(relaxed = true)
    private val settingsRepository = mockk<SettingsRepository>(relaxed = true)
    private val cameraScanResults = Channel<ScanResult>(Channel.UNLIMITED)

    private val found = ScanResult.Success("5901234123457", SupportedFormat.EAN_13, "#66BB6A")

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { cameraPermissionHelper.isPermissionGranted() } returns true
        every { scanResultRepository.cameraScanResult } returns cameraScanResults.receiveAsFlow()
        every { settingsRepository.explanationAboutCardScanIsRequired } returns flowOf(false)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `missing camera permission opens permission screen`() = runTest {
        every { cameraPermissionHelper.isPermissionGranted() } returns false

        createViewModel().baseEvents.test {
            assertEquals(BaseEvent.Navigate(PermissionRoute(), popUpTo = CardListRoute::class), awaitItem())
        }
    }

    @Test
    fun `missing camera permission opens permission screen for existing card`() = runTest {
        every { cameraPermissionHelper.isPermissionGranted() } returns false

        createViewModel(cardId = CARD_ID).baseEvents.test {
            assertEquals(
                BaseEvent.Navigate(PermissionRoute(CARD_ID), popUpTo = CardScanRoute::class, isPopUpToInclusive = true),
                awaitItem(),
            )
        }
    }

    @Test
    fun `adding manually is offered only for a new card`() {
        assertTrue(createViewModel().state.value.addManuallyFabIsVisible)
        assertFalse(createViewModel(cardId = CARD_ID).state.value.addManuallyFabIsVisible)
    }

    @Test
    fun `explanation is shown for a while and then not again`() = runTest(StandardTestDispatcher().also { Dispatchers.setMain(it) }) {
        every { settingsRepository.explanationAboutCardScanIsRequired } returns flowOf(true)
        val viewModel = createViewModel()

        runCurrent()
        assertTrue(viewModel.state.value.explanationIsVisible)

        advanceTimeBy(5001)
        assertFalse(viewModel.state.value.explanationIsVisible)
        coVerify { settingsRepository.disableExplanationAboutCardScan() }
    }

    @Test
    fun `explanation is not shown when scanning for existing card`() = runTest(StandardTestDispatcher().also { Dispatchers.setMain(it) }) {
        every { settingsRepository.explanationAboutCardScanIsRequired } returns flowOf(true)
        val viewModel = createViewModel(cardId = CARD_ID)

        runCurrent()

        assertFalse(viewModel.state.value.explanationIsVisible)
    }

    @Test
    fun `barcode found by camera is offered once it stays found`() = runTest(StandardTestDispatcher().also { Dispatchers.setMain(it) }) {
        val viewModel = createViewModel()
        runCurrent()

        cameraScanResults.send(found)
        advanceUntilIdle()
        assertEquals(found, viewModel.state.value.preliminaryScanResult)

        cameraScanResults.send(ScanResult.Nothing)
        advanceUntilIdle()
        assertNull(viewModel.state.value.preliminaryScanResult)
    }

    @Test
    fun `offered barcode adds new card and opens it`() = runTest(StandardTestDispatcher().also { Dispatchers.setMain(it) }) {
        coEvery {
            cardRepository.insertNewCard(content = found.content, format = found.format, color = found.color)
        } returns NEW_CARD_ID
        val viewModel = createViewModel()
        runCurrent()
        cameraScanResults.send(found)
        advanceUntilIdle()

        viewModel.baseEvents.test {
            viewModel.onPreliminaryResultButtonClicked()
            advanceUntilIdle()

            assertEquals(
                BaseEvent.Navigate(CardDisplayRoute(NEW_CARD_ID), popUpTo = CardListRoute::class),
                awaitItem(),
            )
            assertNull(viewModel.state.value.preliminaryScanResult)
        }
    }

    @Test
    fun `offered barcode updates existing card and opens its editing`() = runTest(StandardTestDispatcher().also { Dispatchers.setMain(it) }) {
        val viewModel = createViewModel(cardId = CARD_ID)
        runCurrent()
        cameraScanResults.send(found)
        advanceUntilIdle()

        viewModel.baseEvents.test {
            viewModel.onPreliminaryResultButtonClicked()
            advanceUntilIdle()

            assertEquals(BaseEvent.Navigate(CardEditRoute(CARD_ID), popUpTo = CardEditRoute::class, isPopUpToInclusive = true), awaitItem())
            coVerify { cardRepository.updateCardContentAndFormat(CARD_ID, found.content, found.format) }
        }
    }

    @Test
    fun `select file click requests file selection once`() {
        val viewModel = createViewModel()

        viewModel.onSelectFileFabClicked()
        assertTrue(viewModel.state.value.launchBarcodeFileSelectionRequest)

        viewModel.onBarcodeFileSelectionRequestLaunched()
        assertFalse(viewModel.state.value.launchBarcodeFileSelectionRequest)
    }

    @Test
    fun `selected file opens cropping`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onBarcodeFileSelectionRequestResult(IMAGE_URI)

            assertEquals(BaseEvent.Navigate(CardCropRoute(IMAGE_URI), popUpTo = CardListRoute::class), awaitItem())
        }
    }

    @Test
    fun `selected file opens cropping for existing card`() = runTest {
        val viewModel = createViewModel(cardId = CARD_ID)

        viewModel.baseEvents.test {
            viewModel.onBarcodeFileSelectionRequestResult(IMAGE_URI)

            assertEquals(
                BaseEvent.Navigate(CardCropRoute(IMAGE_URI, CARD_ID)),
                awaitItem(),
            )
        }
    }

    @Test
    fun `cancelled file selection does nothing`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onBarcodeFileSelectionRequestResult(null)

            expectNoEvents()
        }
    }

    @Test
    fun `adding manually adds empty card and opens its editing`() = runTest {
        coEvery { cardRepository.insertNewCard() } returns NEW_CARD_ID
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onAddManuallyFabClicked()

            assertEquals(
                BaseEvent.Navigate(CardDisplayRoute(NEW_CARD_ID, openCardEdit = true), popUpTo = CardListRoute::class),
                awaitItem(),
            )
        }
    }

    private fun createViewModel(cardId: Long = Card.NEW_CARD_ID) = CardScanViewModel(
        SavedStateHandle(mapOf("cardId" to cardId)),
        cameraPermissionHelper,
        cardRepository,
        scanResultRepository,
        settingsRepository,
    )
}
