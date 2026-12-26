package my.cardholder.ui.coffee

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
import my.cardholder.data.CoffeeRepository
import my.cardholder.data.model.Coffee
import my.cardholder.ui.base.BaseEvent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoffeeViewModelTest {

    private val coffees = MutableStateFlow(
        listOf(
            Coffee(id = "coffee.espresso", isPurchased = false),
            Coffee(id = "coffee.latte", isPurchased = false),
        )
    )

    private val coffeeRepository = mockk<CoffeeRepository> {
        every { coffees } returns this@CoffeeViewModelTest.coffees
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
    fun `state contains coffees`() = runTest {
        val viewModel = CoffeeViewModel(coffeeRepository)

        viewModel.state.test {
            assertEquals(coffees.value, awaitItem().coffees)
        }
    }

    @Test
    fun `state shows coffee purchased later`() = runTest {
        val viewModel = CoffeeViewModel(coffeeRepository)

        viewModel.state.test {
            awaitItem()
            coffees.value = listOf(
                Coffee(id = "coffee.espresso", isPurchased = true),
                Coffee(id = "coffee.latte", isPurchased = false),
            )

            assertEquals(listOf(true, false), awaitItem().coffees.map { it.isPurchased })
        }
    }

    @Test
    fun `clicking coffee starts its purchase`() = runTest {
        val viewModel = CoffeeViewModel(coffeeRepository)

        viewModel.baseEvents.test {
            viewModel.onCoffeeItemClicked("coffee.latte")

            assertEquals(BaseEvent.PurchaseProduct("coffee.latte"), awaitItem())
        }
    }
}
