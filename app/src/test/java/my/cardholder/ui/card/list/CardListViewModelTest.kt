package my.cardholder.ui.card.list

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.data.CardRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.CardAndCategory
import my.cardholder.data.model.NumOfColumns
import my.cardholder.data.model.SupportedFormat
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CardBackupRoute
import my.cardholder.ui.navigation.CardDisplayRoute
import my.cardholder.ui.navigation.CardSearchRoute
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardListViewModelTest {

    private val cardRepository = mockk<CardRepository>()
    private val settingsRepository = mockk<SettingsRepository>()
    private val cardsAndCategories = MutableStateFlow<List<CardAndCategory>?>(null)
    private val numOfColumns = MutableStateFlow(NumOfColumns.ONE)

    private val first = cardAndCategory(id = 1, position = 0)
    private val second = cardAndCategory(id = 2, position = 1)
    private val third = cardAndCategory(id = 3, position = 2)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        // Null stands for the cards not loaded yet
        every { cardRepository.cardsAndCategories } returns
            cardsAndCategories.filterNotNull()
        every { settingsRepository.numOfColumns } returns numOfColumns
        coEvery { cardRepository.updateCardPositions(any()) } returns Unit
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `nothing is shown until cards are loaded`() {
        val viewModel = createViewModel()

        assertEquals(CardListState.Loading, viewModel.state.value)
    }

    @Test
    fun `no cards show the empty list`() {
        val viewModel = createViewModel()

        cardsAndCategories.value = emptyList()

        assertEquals(CardListState.Empty, viewModel.state.value)
    }

    @Test
    fun `cards are shown in the chosen number of columns`() {
        val viewModel = createViewModel()
        cardsAndCategories.value = listOf(first, second)

        numOfColumns.value = NumOfColumns.THREE

        assertEquals(CardListState.Success(listOf(first, second), spanCount = 3), viewModel.state.value)
    }

    @Test
    fun `dragged card moves in the list`() {
        val viewModel = createViewModel()
        cardsAndCategories.value = listOf(first, second, third)

        viewModel.onCardMoved(fromIndex = 0, toIndex = 2)

        assertEquals(listOf(second, third, first), successState(viewModel).cardsAndCategories)
    }

    @Test
    fun `move outside the list is ignored`() {
        val viewModel = createViewModel()
        cardsAndCategories.value = listOf(first, second)

        viewModel.onCardMoved(fromIndex = 0, toIndex = 2)

        assertEquals(listOf(first, second), successState(viewModel).cardsAndCategories)
    }

    @Test
    fun `dropped card saves the new order`() = runTest {
        val viewModel = createViewModel()
        cardsAndCategories.value = listOf(first, second, third)
        viewModel.onCardMoved(fromIndex = 2, toIndex = 0)

        viewModel.onCardDropped()

        coVerify { cardRepository.updateCardPositions(listOf(third.card, first.card, second.card)) }
    }

    @Test
    fun `nothing is saved when there are no cards to drop`() = runTest {
        val viewModel = createViewModel()
        cardsAndCategories.value = emptyList()

        viewModel.onCardDropped()

        coVerify(exactly = 0) { cardRepository.updateCardPositions(any()) }
    }

    @Test
    fun `clicked card opens it`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onCardClicked(2)

            assertEquals(BaseEvent.Navigate(CardDisplayRoute(2)), awaitItem())
        }
    }

    @Test
    fun `import button opens only the import of cards`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onImportCardsFabClicked()

            assertEquals(
                BaseEvent.Navigate(CardBackupRoute(showOnlyImportButtons = true)),
                awaitItem(),
            )
        }
    }

    @Test
    fun `search button opens the search`() = runTest {
        val viewModel = createViewModel()

        viewModel.baseEvents.test {
            viewModel.onSearchFabClicked()

            assertEquals(BaseEvent.Navigate(CardSearchRoute), awaitItem())
        }
    }

    private fun createViewModel() = CardListViewModel(cardRepository, settingsRepository)

    private fun successState(viewModel: CardListViewModel) = viewModel.state.value as CardListState.Success

    private fun cardAndCategory(id: Long, position: Int) = CardAndCategory(
        card = Card(
            id = id,
            name = "Card $id",
            position = position,
            isPinned = false,
            content = "content $id",
            color = "#66BB6A",
            format = SupportedFormat.QR_CODE,
            path = null,
            changedAt = 0L,
        ),
        category = null,
    )
}
