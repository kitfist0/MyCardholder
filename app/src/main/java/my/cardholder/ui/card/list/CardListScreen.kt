package my.cardholder.ui.card.list

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt
import my.cardholder.R
import my.cardholder.data.model.Card
import my.cardholder.data.model.Card.Companion.getColorInt
import my.cardholder.data.model.CardAndCategory
import my.cardholder.data.model.Category
import my.cardholder.data.model.SupportedFormat
import my.cardholder.data.model.isSquare
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.list.CardStack.cardStackItem
import my.cardholder.ui.card.list.CardStack.extendedUp
import my.cardholder.ui.common.rememberLogoBitmap
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared
import my.cardholder.util.ContentColor
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState

// A real bank card (ISO/IEC 7810 ID-1, 85.60 × 53.98 mm)
private const val REAL_ASPECT_RATIO = 85.60f / 53.98f

// In a three-column list cards are too narrow, so they show only the logo and the name
private const val COMPACT_SPAN_COUNT = 3

// Pixels the list must scroll by in one go to hide or show the search button
private const val SEARCH_FAB_SCROLL_THRESHOLD = 10

private val CARD_MARGIN = 4.dp
private val CARD_CORNER_RADIUS = 16.dp

@Composable
fun CardListScreen(
    viewModel: CardListViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CardListContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onCardClick = viewModel::onCardClicked,
        onCardMove = viewModel::onCardMoved,
        onCardDrop = viewModel::onCardDropped,
        onImportCardsClick = viewModel::onImportCardsFabClicked,
        onSearchClick = viewModel::onSearchFabClicked,
    )
}

@Composable
private fun CardListContent(
    state: CardListState,
    snackbarHostState: SnackbarHostState,
    onCardClick: (Long) -> Unit,
    onCardMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onCardDrop: () -> Unit,
    onImportCardsClick: () -> Unit,
    onSearchClick: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    var isSearchFabVisible by rememberSaveable { mutableStateOf(true) }
    val searchFabScrollConnection = remember(gridState) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                when {
                    consumed.y < -SEARCH_FAB_SCROLL_THRESHOLD -> isSearchFabVisible = false
                    consumed.y > SEARCH_FAB_SCROLL_THRESHOLD -> isSearchFabVisible = true
                }
                return Offset.Zero
            }
        }
    }
    // At the first card the button is always shown, also when the list stops scrolling, e.g. with more columns
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.canScrollBackward }
            .collect { canScrollBackward -> if (!canScrollBackward) isSearchFabVisible = true }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            when (state) {
                is CardListState.Empty -> ExtendedFloatingActionButton(
                    onClick = onImportCardsClick,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(stringResource(R.string.card_list_import_fab_title))
                }
                is CardListState.Success -> AnimatedVisibility(
                    visible = isSearchFabVisible,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    FloatingActionButton(
                        onClick = onSearchClick,
                        modifier = Modifier.shared(SharedElement.CARD_SEARCH),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_search),
                            contentDescription = stringResource(R.string.card_search_label),
                        )
                    }
                }
                is CardListState.Loading -> Unit
            }
        },
        // The cards go under the status bar, and the bottom navigation is below the screen
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(searchFabScrollConnection),
        ) {
            when (state) {
                is CardListState.Loading -> Unit
                is CardListState.Empty -> Text(
                    text = stringResource(R.string.card_list_no_cards_message),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.titleMedium,
                )
                is CardListState.Success -> Cards(
                    cards = state.cardsAndCategories,
                    spanCount = state.spanCount,
                    gridState = gridState,
                    onCardClick = onCardClick,
                    onCardMove = onCardMove,
                    onCardDrop = onCardDrop,
                )
            }
            // Fades the cards out under the status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(
                        Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, Color.Transparent))
                    ),
            )
        }
    }
}

/**
 * The cards in [spanCount] columns, which can be reordered by dragging after a long press.
 * A single column is a stack of overlapping cards (see [CardStack]).
 */
@Composable
private fun Cards(
    cards: List<CardAndCategory>,
    spanCount: Int,
    gridState: LazyGridState,
    onCardClick: (Long) -> Unit,
    onCardMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onCardDrop: () -> Unit,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val isStack = spanCount == 1
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val pileLayoutSpacePx = with(density) { CardStack.PILE_LAYOUT_SPACE.roundToPx() }
    val stackTop = statusBarTop + CardStack.TOP_SPACE
    val spread = remember(density) { CardStackSpread(with(density) { CardStack.MAX_SPREAD.toPx() }) }
    val shadow = remember(density) {
        with(density) { CardStackShadow(CardStack.SHADOW_HEIGHT.toPx(), CARD_CORNER_RADIUS.toPx()) }
    }
    val reorderableState = rememberReorderableLazyGridState(gridState) { from, to ->
        onCardMove(from.index, to.index)
    }

    // A new card is added at the top, so the list scrolls up to show it
    var previousCardCount by remember { mutableIntStateOf(cards.size) }
    LaunchedEffect(cards.size) {
        if (cards.size > previousCardCount) {
            gridState.animateScrollToItem(0)
        }
        previousCardCount = cards.size
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(spanCount),
        modifier = if (isStack) Modifier.fillMaxSize().extendedUp(pileLayoutSpacePx) else Modifier.fillMaxSize(),
        state = gridState,
        contentPadding = PaddingValues(
            start = CARD_MARGIN,
            top = if (isStack) with(density) { pileLayoutSpacePx.toDp() } + stackTop else statusBarTop,
            end = CARD_MARGIN,
        ),
        overscrollEffect = if (isStack) spread else rememberOverscrollEffect(),
    ) {
        items(cards, key = { it.card.id }) { cardAndCategory ->
            val key = cardAndCategory.card.id
            val isLast = key == cards.last().card.id
            ReorderableItem(
                state = reorderableState,
                key = key,
                // Every card of the stack but the last one is covered by the next one, below its top
                modifier = if (isStack && !isLast) Modifier.height(CardStack.STRIDE) else Modifier,
            ) { isDragged ->
                val interactionSource = remember { MutableInteractionSource() }
                val isFirst = key == cards.first().card.id
                CardItem(
                    cardAndCategory = cardAndCategory,
                    spanCount = spanCount,
                    interactionSource = interactionSource,
                    onClick = { onCardClick(key) },
                    modifier = Modifier
                        .then(
                            if (isStack) {
                                Modifier
                                    .cardStackItem(gridState, key, spread, isDragged)
                                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                                    .padding(CARD_MARGIN)
                                    .drawBehind {
                                        if (!isFirst && !isDragged) {
                                            with(shadow) { drawShadow() }
                                        }
                                    }
                            } else {
                                Modifier.padding(CARD_MARGIN)
                            }
                        )
                        .longPressDraggableHandle(
                            onDragStarted = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                            onDragStopped = onCardDrop,
                            interactionSource = interactionSource,
                        ),
                )
            }
        }
    }
}

@Composable
private fun CardItem(
    cardAndCategory: CardAndCategory,
    spanCount: Int,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val card = cardAndCategory.card
    val categoryName = cardAndCategory.category?.name.orEmpty()
    val cardColor = card.getColorInt()
    // Text goes on the card's own color, which may be light or dark in either app theme
    val textColorInt = ContentColor.on(cardColor)
    val textColor = Color(textColorInt)
    val isCompact = spanCount >= COMPACT_SPAN_COUNT
    // In a single-column list cards overlap, so the category is moved to the top of the card
    val isCategoryAtTop = spanCount == 1
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (spanCount == 1) Modifier.realCardProportions() else Modifier)
            .clip(RoundedCornerShape(CARD_CORNER_RADIUS))
            .background(cardBrush(cardColor, textColorInt))
            .clickable(interactionSource = interactionSource, indication = ripple(), onClick = onClick)
            .padding(if (isCompact) 12.dp else 16.dp),
    ) {
        Column {
            Row {
                // Only the logo and the name move to the card screen, the rest of it just appears
                CardLogo(
                    card = card,
                    modifier = Modifier
                        .size(if (isCompact) 56.dp else 100.dp)
                        .shared(SharedElement.CARD_LOGO, card.id),
                )
                if (isCategoryAtTop) {
                    Text(
                        text = categoryName,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        color = textColor,
                        textAlign = TextAlign.End,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Text(
                text = card.name,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .shared(SharedElement.CARD_NAME, card.id),
                color = textColor,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.headlineSmall,
            )
            if (!isCompact) {
                Text(
                    text = card.content,
                    color = textColor,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!isCategoryAtTop) {
                    Text(
                        text = categoryName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        color = textColor,
                        textAlign = TextAlign.End,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

/** The logo on a white rounded square, or the kind of the barcode until the logo is loaded */
@Composable
private fun CardLogo(card: Card, modifier: Modifier = Modifier) {
    val logo = rememberLogoBitmap(card.logo)
    if (logo != null) {
        Image(
            bitmap = logo,
            contentDescription = null,
            modifier = modifier,
            alignment = Alignment.TopStart,
            contentScale = ContentScale.Fit,
        )
    } else {
        Image(
            painter = painterResource(if (card.format.isSquare()) R.drawable.ic_qr_code else R.drawable.ic_barcode),
            contentDescription = null,
            modifier = modifier.background(Color.White, RoundedCornerShape(16.dp)),
            colorFilter = ColorFilter.tint(Color.Black),
        )
    }
}

/**
 * The card color, whose corner under the card name moves away from the text color: lighter under
 * dark text and darker under light text, so the text is at least as readable there as on the card color.
 */
private fun cardBrush(colorInt: Int, textColorInt: Int): Brush {
    val awayFromText = if (ColorUtils.calculateLuminance(textColorInt) < 0.5) android.graphics.Color.WHITE else android.graphics.Color.BLACK
    val bottomStartColor = ColorUtils.blendARGB(colorInt, awayFromText, 0.2f)
    return Brush.linearGradient(
        colors = listOf(Color(bottomStartColor), Color(colorInt)),
        start = Offset(0f, Float.POSITIVE_INFINITY),
        end = Offset(Float.POSITIVE_INFINITY, 0f),
    )
}

/** As high as a real bank card of the same width, but never lower than its content */
private fun Modifier.realCardProportions(): Modifier = layout { measurable, constraints ->
    val realHeight = (constraints.maxWidth / REAL_ASPECT_RATIO).roundToInt()
    val placeable = measurable.measure(
        constraints.copy(minHeight = maxOf(constraints.minHeight, realHeight).coerceAtMost(constraints.maxHeight))
    )
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

private fun previewCard(id: Long, name: String, color: String, category: String?) = CardAndCategory(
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
    category = category?.let { Category(id = id, name = it) },
)

private val previewCards = listOf(
    previewCard(1, "Coffee shop", "#66BB6A", "Food"),
    previewCard(2, "Bookstore", "#5C6BC0", null),
    previewCard(3, "Pharmacy", "#EF5350", "Health"),
)

@Preview(name = "Light")
@Composable
private fun CardListContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardListPreviewContent(CardListState.Success(previewCards, spanCount = 1))
    }
}

@Preview(name = "Dark")
@Composable
private fun CardListContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardListPreviewContent(CardListState.Success(previewCards, spanCount = 2))
    }
}

@Composable
private fun CardListPreviewContent(state: CardListState) {
    CardListContent(
        state = state,
        snackbarHostState = remember { SnackbarHostState() },
        onCardClick = {},
        onCardMove = { _, _ -> },
        onCardDrop = {},
        onImportCardsClick = {},
        onSearchClick = {},
    )
}
