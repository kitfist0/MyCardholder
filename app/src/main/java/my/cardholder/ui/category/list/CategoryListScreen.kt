package my.cardholder.ui.category.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared

@Composable
fun CategoryListScreen(
    viewModel: CategoryListViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategoryListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onCategoryClick = viewModel::onCategoryListItemClicked,
        onAddCategoryClick = viewModel::onAddCategoryFabClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryListContent(
    state: CategoryListState,
    snackbarHostState: SnackbarHostState,
    onCategoryClick: (CategoryListItem) -> Unit,
    onAddCategoryClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.category_list_label)) })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddCategoryClick,
                // 32dp from the screen edges together with the default 16dp
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.category_list_add_category_fab_content_description),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (state) {
            is CategoryListState.Empty -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(state.messageRes),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            is CategoryListState.Success -> LazyColumn(
                contentPadding = PaddingValues(
                    start = 4.dp,
                    top = innerPadding.calculateTopPadding(),
                    end = 4.dp,
                    bottom = innerPadding.calculateBottomPadding(),
                ),
            ) {
                items(
                    items = state.categoriesAndCards,
                    key = { item -> item.categoryId },
                ) { item ->
                    CategoryItem(item = item, onClick = { onCategoryClick(item) })
                }
            }
        }
    }
}

@Composable
private fun CategoryItem(
    item: CategoryListItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.categoryName,
            modifier = Modifier
                .weight(2f)
                .shared(SharedElement.CATEGORY_NAME, item.categoryId),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.numOfCards.toString(),
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.ic_two_cards),
                contentDescription = null,
                // As colorControlNormal the icon is tinted with
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CategoryListContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CategoryListPreviewContent(
            CategoryListState.Success(
                listOf(
                    CategoryListItem(categoryId = 1L, categoryName = "Food", numOfCards = 2),
                    CategoryListItem(categoryId = 2L, categoryName = "Leisure", numOfCards = 3),
                    CategoryListItem(categoryId = 3L, categoryName = "Transport", numOfCards = 0),
                )
            )
        )
    }
}

@Preview(name = "Dark, empty")
@Composable
private fun CategoryListContentDarkEmptyPreview() {
    CardholderTheme(darkTheme = true) {
        CategoryListPreviewContent(CategoryListState.Empty())
    }
}

@Composable
private fun CategoryListPreviewContent(state: CategoryListState) {
    CategoryListContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onCategoryClick = {},
        onAddCategoryClick = {},
    )
}
