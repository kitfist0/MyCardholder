package my.cardholder.ui.card.search

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.data.CardRepository
import my.cardholder.data.CategoryRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.Category
import my.cardholder.data.model.CategoryAndCards
import my.cardholder.data.model.SupportedFormat
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardListRoute
import my.cardholder.ui.navigation.CategoryListRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardSearchViewModelTest {

    private companion object {
        const val CATEGORY_ID = 2L
    }

    private val dispatcher: TestDispatcher = StandardTestDispatcher()
    private val cardRepository = mockk<CardRepository>()
    private val categoryRepository = mockk<CategoryRepository>()

    private val card = Card(
        id = 6,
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
        Dispatchers.setMain(dispatcher)
        coEvery { categoryRepository.getCategoryNames() } returns listOf("Food", "Shops")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `categories are offered after the item to edit them`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        runCurrent()

        assertEquals(
            CardSearchState.SearchInAllCategories(
                listOf(
                    CardSearchCategoryItem.HeaderItem.EditCategories,
                    CardSearchCategoryItem.DefaultItem("Food"),
                    CardSearchCategoryItem.DefaultItem("Shops"),
                )
            ),
            viewModel.state.value,
        )
    }

    @Test
    fun `adding categories is offered when there are none`() = runTest(dispatcher) {
        coEvery { categoryRepository.getCategoryNames() } returns emptyList()

        val viewModel = createViewModel()
        runCurrent()

        assertEquals(
            CardSearchState.SearchInAllCategories(listOf(CardSearchCategoryItem.HeaderItem.AddCategories)),
            viewModel.state.value,
        )
    }

    @Test
    fun `typed name finds cards once typing pauses`() = runTest(dispatcher) {
        coEvery { cardRepository.searchCardsBy("cof") } returns listOf(card)
        val viewModel = createViewModel()
        runCurrent()

        viewModel.onSearchTextChanged("c")
        advanceTimeBy(100)
        viewModel.onSearchTextChanged("cof")
        advanceUntilIdle()

        assertEquals(CardSearchState.Success(listOf(card)), viewModel.state.value)
        coVerify(exactly = 0) { cardRepository.searchCardsBy("c") }
    }

    @Test
    fun `nothing found is shown when no card matches`() = runTest(dispatcher) {
        coEvery { cardRepository.searchCardsBy("xyz") } returns emptyList()
        val viewModel = createViewModel()

        viewModel.onSearchTextChanged("xyz")
        advanceUntilIdle()

        assertEquals(CardSearchState.NothingFound, viewModel.state.value)
    }

    @Test
    fun `erased text brings back categories`() = runTest(dispatcher) {
        coEvery { cardRepository.searchCardsBy("cof") } returns listOf(card)
        val viewModel = createViewModel()
        viewModel.onSearchTextChanged("cof")
        advanceUntilIdle()

        viewModel.onSearchTextChanged("")
        advanceUntilIdle()

        assertEquals(
            CardSearchCategoryItem.HeaderItem.EditCategories,
            (viewModel.state.value as CardSearchState.SearchInAllCategories).categories.first(),
        )
    }

    @Test
    fun `chosen category shows its cards and limits the search to it`() = runTest(dispatcher) {
        coEvery { categoryRepository.getCategoryAndCards("Shops") } returns
            CategoryAndCards(Category(id = CATEGORY_ID, name = "Shops"), listOf(card))
        coEvery { cardRepository.searchCardsBy("cof", CATEGORY_ID) } returns listOf(card)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onCategoryItemClicked("Shops")
        advanceUntilIdle()
        assertEquals(CardSearchState.SearchInCategory("Shops", listOf(card)), viewModel.state.value)

        viewModel.onSearchTextChanged("cof")
        advanceUntilIdle()
        coVerify { cardRepository.searchCardsBy("cof", CATEGORY_ID) }
    }

    @Test
    fun `header item opens categories`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onHeaderItemClicked()
            advanceUntilIdle()

            assertEquals(BaseEvent.Navigate(CategoryListRoute, popUpTo = CardListRoute::class), awaitItem())
        }
    }

    @Test
    fun `found card opens it`() = runTest(dispatcher) {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onCardClicked(card.id)
            advanceUntilIdle()

            assertEquals(
                BaseEvent.Navigate(CardDisplayRoute(card.id), popUpTo = CardListRoute::class),
                awaitItem(),
            )
        }
    }

    private fun createViewModel() = CardSearchViewModel(cardRepository, categoryRepository)
}
