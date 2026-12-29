package my.cardholder.ui.card.crop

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
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardCropViewModelTest {

    private companion object {
        const val IMAGE_URI = "content://images/1"
        const val CROPPED_IMAGE_URI = "file://cache/cropped.jpg"
        const val CARD_ID = 9L
        const val NEW_CARD_ID = 12L
    }

    private val cardRepository = mockk<CardRepository>(relaxed = true)
    private val scanResultRepository = mockk<ScanResultRepository>(relaxed = true)
    private val scanResults = Channel<ScanResult>(Channel.UNLIMITED)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { scanResultRepository.fileScanResult } returns scanResults.receiveAsFlow()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `selected image is shown for cropping`() {
        val viewModel = createViewModel()

        assertEquals(selection(startProcessing = false), viewModel.state.value)
    }

    @Test
    fun `ok click starts cropping`() {
        val viewModel = createViewModel()

        viewModel.onOkFabClicked()

        assertEquals(selection(startProcessing = true), viewModel.state.value)
    }

    @Test
    fun `started cropping shows processing`() {
        val viewModel = createViewModel()
        viewModel.onOkFabClicked()

        viewModel.onProcessingStarted()

        assertEquals(CardCropState.Processing, viewModel.state.value)
    }

    @Test
    fun `cropped image is scanned`() = runTest {
        val viewModel = createViewModel()

        viewModel.onProcessingCompleted(CROPPED_IMAGE_URI)

        coVerify { scanResultRepository.scan(CROPPED_IMAGE_URI) }
    }

    @Test
    fun `failed cropping scans nothing`() = runTest {
        val viewModel = createViewModel()

        viewModel.onProcessingCompleted(null)

        coVerify(exactly = 0) { scanResultRepository.scan(any<String>()) }
    }

    @Test
    fun `found barcode adds new card and opens it`() = runTest {
        coEvery {
            cardRepository.insertNewCard(content = "123", format = SupportedFormat.QR_CODE, color = "#FFFFFF")
        } returns NEW_CARD_ID
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            scanResults.send(ScanResult.Success("123", SupportedFormat.QR_CODE, "#FFFFFF"))

            assertEquals(
                BaseEvent.Navigate(CardDisplayRoute(NEW_CARD_ID), popUpTo = CardListRoute::class),
                awaitItem(),
            )
        }
    }

    @Test
    fun `found barcode updates existing card and opens its editing`() = runTest {
        val viewModel = createViewModel(cardId = CARD_ID)

        viewModel.baseEvents.test {
            scanResults.send(ScanResult.Success("123", SupportedFormat.EAN_13))

            assertEquals(
                BaseEvent.Navigate(CardEditRoute(CARD_ID), popUpTo = CardEditRoute::class, isPopUpToInclusive = true),
                awaitItem(),
            )
            coVerify { cardRepository.updateCardContentAndFormat(CARD_ID, "123", SupportedFormat.EAN_13) }
            coVerify(exactly = 0) { cardRepository.insertNewCard(content = any(), format = any(), color = any()) }
        }
    }

    @Test
    fun `no barcode found brings back cropping and shows snack`() = runTest {
        val viewModel = createViewModel()
        viewModel.onOkFabClicked()
        viewModel.onProcessingStarted()

        viewModel.baseEvents.test {
            scanResults.send(ScanResult.Nothing)

            assertEquals(BaseEvent.SnackMessage(Text.Resource(R.string.snack_message_barcode_not_found)), awaitItem())
            assertEquals(selection(startProcessing = false), viewModel.state.value)
        }
    }

    @Test
    fun `scan failure brings back cropping and shows error`() = runTest {
        val viewModel = createViewModel()
        viewModel.onOkFabClicked()
        viewModel.onProcessingStarted()
        val error = IllegalStateException("broken image")

        viewModel.baseEvents.test {
            scanResults.send(ScanResult.Failure(error))

            assertEquals(BaseEvent.SnackMessage(Text.Simple(error.toString())), awaitItem())
            assertEquals(selection(startProcessing = false), viewModel.state.value)
        }
    }

    private fun selection(startProcessing: Boolean) = CardCropState.Selection(
        selectedImageUri = IMAGE_URI,
        startProcessingEvent = startProcessing,
    )

    private fun createViewModel(cardId: Long = Card.NEW_CARD_ID) = CardCropViewModel(
        SavedStateHandle(mapOf("imageUri" to IMAGE_URI, "cardId" to cardId)),
        cardRepository,
        scanResultRepository,
    )
}
