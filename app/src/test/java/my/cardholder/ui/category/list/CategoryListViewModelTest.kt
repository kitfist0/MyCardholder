package my.cardholder.ui.category.list

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.data.CategoryRepository
import my.cardholder.data.model.Card
import my.cardholder.data.model.Category
import my.cardholder.data.model.CategoryAndCards
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryListViewModelTest {

    private val categoriesAndCards = MutableStateFlow<List<CategoryAndCards>>(emptyList())

    private val categoryRepository = mockk<CategoryRepository> {
        every { categoriesAndCards } returns this@CategoryListViewModelTest.categoriesAndCards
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
    fun `state is empty without categories`() = runTest {
        val viewModel = CategoryListViewModel(categoryRepository)

        viewModel.state.test {
            assertEquals(CategoryListState.Empty(), awaitItem())
        }
    }

    @Test
    fun `state contains categories with their number of cards`() = runTest {
        categoriesAndCards.value = listOf(
            categoryAndCards(id = 1L, name = "Food", numOfCards = 2),
            categoryAndCards(id = 2L, name = "Travel", numOfCards = 0),
        )
        val viewModel = CategoryListViewModel(categoryRepository)

        viewModel.state.test {
            assertEquals(
                CategoryListState.Success(
                    listOf(
                        CategoryListItem(categoryId = 1L, categoryName = "Food", numOfCards = 2),
                        CategoryListItem(categoryId = 2L, categoryName = "Travel", numOfCards = 0),
                    )
                ),
                awaitItem()
            )
        }
    }

    @Test
    fun `state becomes empty when last category is deleted`() = runTest {
        categoriesAndCards.value = listOf(categoryAndCards(id = 1L, name = "Food", numOfCards = 1))
        val viewModel = CategoryListViewModel(categoryRepository)

        viewModel.state.test {
            awaitItem()
            categoriesAndCards.value = emptyList()

            assertEquals(CategoryListState.Empty(), awaitItem())
        }
    }

    @Test
    fun `clicking category navigates to its editing`() = runTest {
        val viewModel = CategoryListViewModel(categoryRepository)

        viewModel.baseEvents.test {
            viewModel.onCategoryListItemClicked(
                CategoryListItem(categoryId = 5L, categoryName = "Food", numOfCards = 0)
            )

            assertEquals(
                BaseEvent.Navigate(CategoryListFragmentDirections.fromCategoryListToCategoryEdit(5L)),
                awaitItem()
            )
        }
    }

    @Test
    fun `clicking add button navigates to new category editing`() = runTest {
        val viewModel = CategoryListViewModel(categoryRepository)

        viewModel.baseEvents.test {
            viewModel.onAddCategoryFabClicked()

            assertEquals(
                BaseEvent.Navigate(
                    CategoryListFragmentDirections.fromCategoryListToCategoryEdit(Category.NEW_CATEGORY_ID)
                ),
                awaitItem()
            )
        }
    }

    private fun categoryAndCards(id: Long, name: String, numOfCards: Int) = CategoryAndCards(
        category = mockk { every { this@mockk.id } returns id; every { this@mockk.name } returns name },
        cards = List(numOfCards) { mockk<Card>() },
    )
}
