package my.cardholder.widget

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.data.model.SupportedFormat
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.CardRow

// Opacities of a disabled button's content and container, as in Material 3
private const val DISABLED_CONTENT_ALPHA = 0.38f
private const val DISABLED_CONTAINER_ALPHA = 0.12f

@Composable
fun CardWidgetConfigureScreen(
    viewModel: CardWidgetConfigureViewModel,
    onBackClick: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CardWidgetConfigureContent(
        state = state,
        onBackClick = onBackClick,
        onCardClick = viewModel::onCardClicked,
        onSaveClick = viewModel::onSaveClicked,
    )
}

@Composable
private fun CardWidgetConfigureContent(
    state: CardWidgetConfigureState,
    onBackClick: () -> Unit,
    onCardClick: (Long) -> Unit,
    onSaveClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widget_configure_title)) },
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
        floatingActionButton = {
            SaveButton(isEnabled = state.isSaveEnabled, onClick = onSaveClick)
        },
    ) { innerPadding ->
        if (!state.isLoading && state.items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.widget_configure_no_cards_message),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        val layoutDirection = LocalLayoutDirection.current
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // The last cards scroll above the save button and the navigation bar
            contentPadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection) + 4.dp,
                top = innerPadding.calculateTopPadding(),
                end = innerPadding.calculateEndPadding(layoutDirection) + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp,
            ),
        ) {
            items(state.items, key = { it.card.id }) { item ->
                CardRow(
                    card = item.card,
                    onClick = { onCardClick(item.card.id) },
                    showContent = false,
                    isSelected = item.isSelected,
                )
            }
        }
    }
}

/** Disabled while no card is selected, as a widget without cards would show nothing */
@Composable
private fun SaveButton(isEnabled: Boolean, onClick: () -> Unit) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    ExtendedFloatingActionButton(
        onClick = { if (isEnabled) onClick() },
        modifier = if (isEnabled) Modifier else Modifier.semantics { disabled() },
        containerColor = if (isEnabled) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA)
        },
        contentColor = if (isEnabled) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
        },
    ) {
        Icon(painter = painterResource(R.drawable.ic_done), contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.widget_configure_save_button))
    }
}

private fun previewItem(id: Long, name: String, color: String, isSelected: Boolean) = CardWidgetConfigureState.Item(
    card = Card(
        id = id,
        name = name,
        position = id.toInt(),
        isPinned = false,
        content = "590123412345$id",
        color = color,
        format = if (id % 2 == 0L) SupportedFormat.QR_CODE else SupportedFormat.EAN_13,
        path = null,
        changedAt = 0L,
    ),
    isSelected = isSelected,
)

@Preview(name = "Light")
@Composable
private fun CardWidgetConfigureContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardWidgetConfigureContent(
            state = CardWidgetConfigureState(
                items = listOf(
                    previewItem(1, "Coffee shop", "#66BB6A", isSelected = true),
                    previewItem(2, "Bookstore", "#5C6BC0", isSelected = false),
                ),
                isSaveEnabled = true,
                isLoading = false,
            ),
            onBackClick = {},
            onCardClick = {},
            onSaveClick = {},
        )
    }
}

@Preview(name = "Dark")
@Composable
private fun CardWidgetConfigureContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardWidgetConfigureContent(
            state = CardWidgetConfigureState(isLoading = false),
            onBackClick = {},
            onCardClick = {},
            onSaveClick = {},
        )
    }
}
