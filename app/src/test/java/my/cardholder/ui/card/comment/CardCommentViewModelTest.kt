package my.cardholder.ui.card.comment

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
import my.cardholder.data.CardRepository
import my.cardholder.data.model.CardAndCategory
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardCommentViewModelTest {

    private companion object {
        const val CARD_ID = 3L
        const val COMMENT = "Discount on Fridays"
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
    fun `state contains card comment`() = runTest {
        val viewModel = createViewModel(comment = COMMENT)

        assertEquals(CardCommentState.Success(COMMENT), viewModel.state.value)
    }

    @Test
    fun `state contains empty comment when card has none`() = runTest {
        val viewModel = createViewModel(comment = null)

        assertEquals(CardCommentState.Success(""), viewModel.state.value)
    }

    @Test
    fun `ok click saves trimmed comment and closes screen`() = runTest {
        val viewModel = createViewModel(comment = COMMENT)
        viewModel.onCardCommentTextChanged("  New comment \n")

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardComment(CARD_ID, "New comment") }
        }
    }

    @Test
    fun `back press saves comment and closes screen`() = runTest {
        val viewModel = createViewModel(comment = COMMENT)
        viewModel.onCardCommentTextChanged("Edited")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardComment(CARD_ID, "Edited") }
        }
    }

    @Test
    fun `unchanged comment is saved as loaded`() = runTest {
        val viewModel = createViewModel(comment = COMMENT)

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardComment(CARD_ID, COMMENT) }
        }
    }

    @Test
    fun `empty comment is saved as no comment`() = runTest {
        val viewModel = createViewModel(comment = COMMENT)
        viewModel.onCardCommentTextChanged("   ")

        viewModel.baseEvents.test {
            viewModel.onOkFabClicked()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardComment(CARD_ID, null) }
        }
    }

    @Test
    fun `card without comment stays without it when nothing is typed`() = runTest {
        val viewModel = createViewModel(comment = null)
        viewModel.onCardCommentTextChanged("")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify { cardRepository.updateCardComment(CARD_ID, null) }
        }
    }

    @Test
    fun `leaving before comment is loaded keeps comment`() = runTest {
        every { cardRepository.getCardAndCategory(CARD_ID) } returns MutableSharedFlow()
        val viewModel = createViewModel()
        viewModel.onCardCommentTextChanged("")

        viewModel.baseEvents.test {
            viewModel.onBackPressed()

            assertEquals(BaseEvent.NavigateUp, awaitItem())
            coVerify(exactly = 0) { cardRepository.updateCardComment(any(), any()) }
        }
    }

    private fun createViewModel(comment: String?): CardCommentViewModel {
        val cardAndCategory = mockk<CardAndCategory> {
            every { card.comment } returns comment
        }
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(cardAndCategory)
        return createViewModel()
    }

    private fun createViewModel() = CardCommentViewModel(
        SavedStateHandle(mapOf("card_id" to CARD_ID)),
        cardRepository,
    )
}
