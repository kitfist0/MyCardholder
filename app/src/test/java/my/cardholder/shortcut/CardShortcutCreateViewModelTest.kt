package my.cardholder.shortcut

import android.content.Intent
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
import my.cardholder.data.CardRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.CardAndCategory
import my.cardholder.data.model.SupportedFormat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardShortcutCreateViewModelTest {

    private val cardRepository = mockk<CardRepository>()
    private val cardShortcutManager = mockk<CardShortcutManager>()
    private val resultIntent = mockk<Intent>()

    private val card = Card(
        id = 4,
        name = "Coffee shop",
        position = 0,
        isPinned = false,
        content = "5901234123457",
        color = "#66BB6A",
        format = SupportedFormat.EAN_13,
        path = null,
        changedAt = 0L,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { cardRepository.cardsAndCategories } returns flowOf(listOf(CardAndCategory(card, null)))
        coEvery { cardRepository.getCard(card.id) } returns card
        coEvery { cardShortcutManager.createShortcutResultIntent(card) } returns resultIntent
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `cards are offered to choose from`() = runTest {
        val viewModel = createViewModel()

        viewModel.cards.test {
            assertEquals(listOf(CardAndCategory(card, null)), expectMostRecentItem())
        }
    }

    @Test
    fun `selected card creates its shortcut`() = runTest {
        val viewModel = createViewModel()

        viewModel.shortcutCreatedEvent.test {
            viewModel.onCardSelected(card.id)

            assertSame(resultIntent, awaitItem())
        }
    }

    @Test
    fun `another card selected meanwhile is ignored`() = runTest {
        val viewModel = createViewModel()

        viewModel.shortcutCreatedEvent.test {
            viewModel.onCardSelected(card.id)
            viewModel.onCardSelected(card.id)

            assertSame(resultIntent, awaitItem())
            expectNoEvents()
        }
        coVerify(exactly = 1) { cardShortcutManager.createShortcutResultIntent(any()) }
    }

    @Test
    fun `deleted card lets another card be selected`() = runTest {
        coEvery { cardRepository.getCard(9) } returns null
        val viewModel = createViewModel()

        viewModel.shortcutCreatedEvent.test {
            viewModel.onCardSelected(9)
            expectNoEvents()

            viewModel.onCardSelected(card.id)
            assertSame(resultIntent, awaitItem())
        }
    }

    private fun createViewModel() = CardShortcutCreateViewModel(cardRepository, cardShortcutManager)
}
