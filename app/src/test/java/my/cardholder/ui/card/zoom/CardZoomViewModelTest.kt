package my.cardholder.ui.card.zoom

import androidx.lifecycle.SavedStateHandle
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
import my.cardholder.data.CardRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.data.model.CardAndCategory
import my.cardholder.data.model.SupportedFormat
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class CardZoomViewModelTest {

    private companion object {
        const val CARD_ID = 7L
    }

    private val cardRepository = mockk<CardRepository>()

    private val card = Card(
        id = CARD_ID,
        name = "Card",
        position = 0,
        isPinned = false,
        content = "content",
        color = "#FFFFFF",
        format = SupportedFormat.QR_CODE,
        path = "/barcodes/7.png",
        changedAt = 0L,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains barcode and color of card`() {
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(CardAndCategory(card, null))

        val viewModel = createViewModel()

        assertEquals(
            CardZoomState.Success(barcodeFile = File("/barcodes/7.png"), cardColor = card.getColorInt()),
            viewModel.state.value,
        )
    }

    @Test
    fun `state stays loading when card is missing`() {
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(null)

        val viewModel = createViewModel()

        assertEquals(CardZoomState.Loading, viewModel.state.value)
    }

    @Test
    fun `close click closes screen`() = runTest {
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(CardAndCategory(card, null))
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onCloseButtonClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
        }
    }

    private fun createViewModel() = CardZoomViewModel(
        SavedStateHandle(mapOf("card_id" to CARD_ID)),
        cardRepository,
    )
}
