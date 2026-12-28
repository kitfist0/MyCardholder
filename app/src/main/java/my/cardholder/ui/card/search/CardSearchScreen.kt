package my.cardholder.ui.card.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.data.model.SupportedFormat
import my.cardholder.data.model.isSquare
import my.cardholder.theme.CardholderTheme

@Composable
fun CardSearchScreen(
    viewModel: CardSearchViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The typed text lives here, as the text field needs it synchronously; the view model gets every change
    val searchTextState = rememberTextFieldState()
    LaunchedEffect(searchTextState) {
        snapshotFlow { searchTextState.text.toString() }
            .collect(viewModel::onSearchTextChanged)
    }

    CardSearchContent(
        state = state,
        searchTextState = searchTextState,
        snackbarHostState = snackbarHostState,
        onCategoryClick = viewModel::onCategoryItemClicked,
        onHeaderClick = viewModel::onHeaderItemClicked,
        onCardClick = viewModel::onCardClicked,
    )
}

@Composable
private fun CardSearchContent(
    state: CardSearchState,
    searchTextState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onCategoryClick: (String) -> Unit,
    onHeaderClick: () -> Unit,
    onCardClick: (Long) -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // The results stay above the keyboard, which is open while searching
                .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
        ) {
            SearchField(state = state, textState = searchTextState)
            when (state) {
                is CardSearchState.SearchInAllCategories -> Categories(
                    categories = state.categories,
                    onCategoryClick = onCategoryClick,
                    onHeaderClick = onHeaderClick,
                )
                is CardSearchState.SearchInCategory -> SearchResults(state.categoryCards, onCardClick)
                is CardSearchState.Success -> SearchResults(state.cards, onCardClick)
                is CardSearchState.NothingFound -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.card_search_nothing_found_message),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(state: CardSearchState, textState: TextFieldState) {
    val focusRequester = remember { FocusRequester() }
    // The keyboard opens right away, as searching is what the screen is for
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    TextField(
        state = textState,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        placeholder = {
            Text(
                text = if (state is CardSearchState.SearchInCategory) {
                    stringResource(R.string.card_search_within_category_hint, state.categoryName)
                } else {
                    stringResource(R.string.card_search_in_all_categories_hint)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = { Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null) },
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        shape = RectangleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
        ),
    )
}

/** Categories to search within, after an item to add or edit them */
@Composable
private fun Categories(
    categories: List<CardSearchCategoryItem>,
    onCategoryClick: (String) -> Unit,
    onHeaderClick: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val headerColors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            leadingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        categories.forEach { item ->
            when (item) {
                CardSearchCategoryItem.HeaderItem.AddCategories -> AssistChip(
                    onClick = onHeaderClick,
                    label = { Text(stringResource(R.string.card_search_add_categories_header_text)) },
                    colors = headerColors,
                    border = null,
                )
                CardSearchCategoryItem.HeaderItem.EditCategories -> AssistChip(
                    onClick = onHeaderClick,
                    label = {
                        Icon(
                            painter = painterResource(R.drawable.ic_edit),
                            contentDescription = stringResource(R.string.category_list_label),
                            modifier = Modifier.size(AssistChipDefaults.IconSize),
                        )
                    },
                    colors = headerColors,
                    border = null,
                )
                is CardSearchCategoryItem.DefaultItem -> AssistChip(
                    onClick = { onCategoryClick(item.name) },
                    label = { Text(item.name) },
                )
            }
        }
    }
}

@Composable
private fun SearchResults(cards: List<Card>, onCardClick: (Long) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        items(cards, key = { it.id }) { card ->
            SearchResult(card = card, onClick = { onCardClick(card.id) })
        }
    }
}

@Composable
private fun SearchResult(card: Card, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A small card of the card color, with the kind of its barcode
        Surface(
            modifier = Modifier.size(width = 55.dp, height = 35.dp),
            shape = RoundedCornerShape(6.dp),
            color = Color(card.getColorInt()),
            shadowElevation = 1.dp,
        ) {
            Box {
                Icon(
                    painter = painterResource(if (card.format.isSquare()) R.drawable.ic_qr_code else R.drawable.ic_barcode),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(20.dp)
                        .background(Color.White),
                    tint = Color.Black,
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = card.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CardSearchContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardSearchPreviewContent(
            CardSearchState.SearchInAllCategories(
                listOf(
                    CardSearchCategoryItem.HeaderItem.EditCategories,
                    CardSearchCategoryItem.DefaultItem("Shops"),
                    CardSearchCategoryItem.DefaultItem("Food"),
                )
            )
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun CardSearchContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardSearchPreviewContent(
            CardSearchState.SearchInCategory(
                categoryName = "Shops",
                categoryCards = listOf(
                    Card(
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
                ),
            )
        )
    }
}

@Composable
private fun CardSearchPreviewContent(state: CardSearchState) {
    CardSearchContent(
        state = state,
        searchTextState = rememberTextFieldState(),
        snackbarHostState = remember { SnackbarHostState() },
        onCategoryClick = {},
        onHeaderClick = {},
        onCardClick = {},
    )
}
