package my.cardholder.ui.card.delete

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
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
import my.cardholder.data.CardRepository
import my.cardholder.data.model.CardAndCategory
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CardListRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteCardViewModelTest {

    private companion object {
        const val CARD_ID = 7L
        const val MISSING_CARD_ID = 8L
    }

    private val cardRepository = mockk<CardRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val cardAndCategory = mockk<CardAndCategory> {
            every { card } returns mockk { every { name } returns "Coffee shop" }
        }
        every { cardRepository.getCardAndCategory(CARD_ID) } returns flowOf(cardAndCategory)
        every { cardRepository.getCardAndCategory(MISSING_CARD_ID) } returns flowOf(null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `state contains card name`() = runTest {
        val viewModel = createViewModel(CARD_ID)

        viewModel.state.test {
            assertEquals("Coffee shop", awaitItem().cardName)
        }
    }

    @Test
    fun `state keeps empty card name when card does not exist`() = runTest {
        val viewModel = createViewModel(MISSING_CARD_ID)

        viewModel.state.test {
            assertEquals("", awaitItem().cardName)
        }
    }

    @Test
    fun `clicking confirmation button deletes card and navigates to card list`() = runTest {
        val viewModel = createViewModel(CARD_ID)

        viewModel.baseEvents.test {
            viewModel.onDeleteConfirmationButtonClicked()

            assertEquals(
                BaseEvent.Navigate(CardListRoute, popUpTo = CardListRoute::class),
                awaitItem()
            )
        }
        coVerify { cardRepository.deleteCard(CARD_ID) }
    }

    private fun createViewModel(cardId: Long) = DeleteCardViewModel(
        SavedStateHandle(mapOf("cardId" to cardId)),
        cardRepository,
    )
}
