package my.cardholder.ui.coffee

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.Coffee
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle

@Composable
fun CoffeeSheet(viewModel: CoffeeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CoffeeContent(
        state = state,
        onCoffeeClick = viewModel::onCoffeeItemClicked,
    )
}

@Composable
private fun CoffeeContent(
    state: CoffeeState,
    onCoffeeClick: (productId: String) -> Unit,
) {
    BottomSheetColumn {
        BottomSheetTitle(text = stringResource(R.string.coffee_dialog_title))
        // A few coffees fit in the sheet, so no lazy list
        state.coffees.forEach { coffee ->
            BottomSheetButton(
                text = coffee.name,
                iconRes = if (coffee.isPurchased) R.drawable.ic_product_purchased else R.drawable.ic_product_default,
                onClick = { onCoffeeClick(coffee.id) },
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CoffeeContentLightPreview() {
    CardholderTheme(darkTheme = false) { CoffeePreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CoffeeContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CoffeePreviewContent() }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun CoffeePreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        CoffeeContent(
            state = CoffeeState(
                coffees = listOf(
                    Coffee(id = "coffee.espresso", isPurchased = true),
                    Coffee(id = "coffee.cappuccino", isPurchased = false),
                    Coffee(id = "coffee.latte", isPurchased = false),
                )
            ),
            onCoffeeClick = {},
        )
    }
}
