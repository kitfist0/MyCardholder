package my.cardholder.ui.card.content

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.R
import my.cardholder.data.CardRepository
import my.cardholder.data.model.CardAndCategory
import my.cardholder.ui.base.BaseEvent
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardContentViewModelTest {

    private companion object {
        const val CARD_ID = 5L
        const val CONTENT = "5901234123457"
    }

    private val cardRepository = mockk<CardRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains card content`() = runTest {
        val viewModel = createViewModel(content = CONTENT)

        assertEquals(CardContentState.Success(CONTENT), viewModel.state.value)
    }

    @Test
    fun `ok click saves trimmed content and closes screen`() = runTest {
        val viewModel = createViewModel(content = CONTENT)
        viewModel.onCardContentTextChanged(" 4006381333931 \n")

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardContent(CARD_ID, "4006381333931") }
        }
    }

    @Test
    fun `back press saves content and closes screen`() = runTest {
        val viewModel = createViewModel(content = CONTENT)
        viewModel.onCardContentTextChanged("4006381333931")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardContent(CARD_ID, "4006381333931") }
        }
    }

    @Test
    fun `unchanged content is saved as loaded`() = runTest {
        val viewModel = createViewModel(content = CONTENT)

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardContent(CARD_ID, CONTENT) }
        }
    }

    @Test
    fun `empty content is not saved and shows error`() = runTest {
        val viewModel = createViewModel(content = CONTENT)
        viewModel.onCardContentTextChanged("  ")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(
                BaseEvent.SnackMessage(Text.Resource(R.string.card_content_empty_text_error_message)),
                awaitItem(),
            )
            coVerify(exactly = 0) { cardRepository.updateCardContent(any(), any()) }
        }
    }

    @Test
    fun `leaving before content is loaded keeps content`() = runTest {
        every { cardRepository.getCardAndCategory(CARD_ID) } returns MutableSharedFlow()
        val viewModel = createViewModel()
        viewModel.onCardContentTextChanged("")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify(exactly = 0) { cardRepository.updateCardContent(any(), any()) }
        }
    }

    private fun createViewModel(content: String): CardContentViewModel {
        val cardAndCategory = mockk<CardAndCategory> {
            every { card.content } returns content
        }
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(cardAndCategory)
        return createViewModel()
    }

    private fun createViewModel() = CardContentViewModel(
        SavedStateHandle(mapOf("card_id" to CARD_ID)),
        cardRepository,
    )
}
