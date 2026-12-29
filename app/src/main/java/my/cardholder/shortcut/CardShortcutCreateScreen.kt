package my.cardholder.shortcut

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.data.model.CardAndCategory
import my.cardholder.data.model.SupportedFormat
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.CardRow

@Composable
fun CardShortcutCreateScreen(
    viewModel: CardShortcutCreateViewModel,
    onBackClick: () -> Unit,
) {
    val cards by viewModel.cards.collectAsStateWithLifecycle()
    CardShortcutCreateContent(
        cards = cards,
        onBackClick = onBackClick,
        onCardClick = viewModel::onCardSelected,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardShortcutCreateContent(
    cards: List<CardAndCategory>,
    onBackClick: () -> Unit,
    onCardClick: (Long) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.shortcut_create_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(androidx.appcompat.R.string.abc_action_bar_up_description),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // The last cards scroll above the navigation bar
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection) + 4.dp,
                top = innerPadding.calculateTopPadding(),
                end = innerPadding.calculateEndPadding(layoutDirection) + 4.dp,
                bottom = innerPadding.calculateBottomPadding(),
            ),
        ) {
            items(cards, key = { it.card.id }) { cardAndCategory ->
                CardRow(
                    card = cardAndCategory.card,
                    onClick = { onCardClick(cardAndCategory.card.id) },
                    showContent = false,
                )
            }
        }
    }
}

private val previewCards = listOf(
    CardAndCategory(
        card = Card(
            id = 1,
            name = "Coffee shop",
            position = 0,
            isPinned = false,
            content = "5901234123457",
            color = "#66BB6A",
            format = SupportedFormat.EAN_13,
            path = null,
            changedAt = 0L,
        ),
        category = null,
    ),
    CardAndCategory(
        card = Card(
            id = 2,
            name = "Bookstore",
            position = 1,
            isPinned = false,
            content = "BOOK-42",
            color = "#5C6BC0",
            format = SupportedFormat.QR_CODE,
            path = null,
            changedAt = 0L,
        ),
        category = null,
    ),
)

@Preview(name = "Light")
@Composable
private fun CardShortcutCreateContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardShortcutCreateContent(cards = previewCards, onBackClick = {}, onCardClick = {})
    }
}

@Preview(name = "Dark")
@Composable
private fun CardShortcutCreateContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardShortcutCreateContent(cards = previewCards, onBackClick = {}, onCardClick = {})
    }
}
