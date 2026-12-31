package my.cardholder.ui.card.display

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.CardSystemBarsEffect
import my.cardholder.ui.common.BarcodeImage
import my.cardholder.ui.common.LogoImage
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared
import my.cardholder.util.ContentColor
import my.cardholder.util.ext.textWithWebLinks

/** The height of the toolbar lying over the bottom of the barcode area */
private val TOOLBAR_HEIGHT = 64.dp

/** @param cardId the card of the screen, whose elements move from the screen that opens it */
@Composable
fun CardDisplayScreen(
    viewModel: CardDisplayViewModel,
    snackbarHostState: SnackbarHostState,
    cardId: Long,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The card color lies under the status bar at the top of the screen
    CardSystemBarsEffect(cardColor = (state as? CardDisplayState.Success)?.cardColor)

    CardDisplayContent(
        state = state,
        cardId = cardId,
        snackbarHostState = snackbarHostState,
        onBarcodeClick = viewModel::onBarcodeImageClicked,
        onShareClick = viewModel::onShareButtonClicked,
        onShortcutClick = viewModel::onShortcutButtonClicked,
        onDeleteClick = viewModel::onDeleteButtonClicked,
        onContentLongClick = viewModel::onCardContentLongClicked,
        onCommentLongClick = viewModel::onCardCommentLongClicked,
        onEditClick = viewModel::onEditFabClicked,
    )
}

@Composable
private fun CardDisplayContent(
    state: CardDisplayState,
    cardId: Long,
    snackbarHostState: SnackbarHostState,
    onBarcodeClick: () -> Unit,
    onShareClick: () -> Unit,
    onShortcutClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onContentLongClick: () -> Unit,
    onCommentLongClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val loadedState = state as? CardDisplayState.Success
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onEditClick,
                // 32dp from the bottom, as the Scaffold already keeps it 16dp away
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .shared(SharedElement.CARD_EDIT_BUTTON, cardId),
            ) {
                Icon(painter = painterResource(R.drawable.ic_edit), contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.card_display_edit_fab_title))
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        // The barcode area goes under the status bar, so only the bottom of the padding is kept
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            BarcodeArea(
                state = loadedState,
                cardId = cardId,
                onBarcodeClick = onBarcodeClick,
                onShareClick = onShareClick,
                onShortcutClick = onShortcutClick,
                onDeleteClick = onDeleteClick,
            )
            CardDetails(
                state = loadedState,
                cardId = cardId,
                onContentLongClick = onContentLongClick,
                onCommentLongClick = onCommentLongClick,
            )
            // Room to scroll a long comment above the edit button
            Spacer(Modifier.height(96.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarcodeArea(
    state: CardDisplayState.Success?,
    cardId: Long,
    onBarcodeClick: () -> Unit,
    onShareClick: () -> Unit,
    onShortcutClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val topInset = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(5f / 4f)
            .shared(SharedElement.CARD, cardId)
            .then(if (state != null) Modifier.background(Color(state.cardColor)) else Modifier)
            .clickable(enabled = state != null, onClick = onBarcodeClick),
    ) {
        if (state != null) {
            // The toolbar lies over the bottom of this area: the barcode stays above it,
            // so that its icons are always on the card color, never on the white barcode
            BarcodeImage(
                barcodeFile = state.barcodeFile,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 32.dp, top = topInset, end = 32.dp, bottom = TOOLBAR_HEIGHT)
                    .shared(SharedElement.CARD_BARCODE, cardId),
            )
            // The icons lie on the card color, which may be light or dark in either app theme
            val iconTint = Color(ContentColor.on(state.cardColor, ContentColor.ICON_CONTRAST))
            TopAppBar(
                title = {},
                modifier = Modifier.align(Alignment.BottomCenter),
                actions = {
                    ToolbarButton(R.drawable.ic_share_two_tone, R.string.card_display_share_menu_button_text, iconTint, onShareClick)
                    ToolbarButton(R.drawable.ic_add_to_home_screen_two_tone, R.string.card_display_shortcut_menu_button_text, iconTint, onShortcutClick)
                    ToolbarButton(R.drawable.ic_delete_two_tone, R.string.card_display_delete_menu_button_text, iconTint, onDeleteClick)
                },
                expandedHeight = TOOLBAR_HEIGHT,
                windowInsets = WindowInsets(0),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        }
    }
}

@Composable
private fun ToolbarButton(
    @DrawableRes iconRes: Int,
    @StringRes labelRes: Int,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = stringResource(labelRes),
            tint = tint,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CardDetails(
    state: CardDisplayState.Success?,
    cardId: Long,
    onContentLongClick: () -> Unit,
    onCommentLongClick: () -> Unit,
) {
    val smallShape = RoundedCornerShape(8.dp)
    val surfaceContainer = MaterialTheme.colorScheme.surfaceContainer
    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
        Row(modifier = Modifier.padding(vertical = 8.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(surfaceContainer, smallShape)
                    .padding(8.dp),
            ) {
                if (state != null) {
                    LogoImage(
                        logoUrl = state.cardLogo,
                        defaultDrawableRes = R.drawable.ic_broken_img,
                        modifier = Modifier
                            .fillMaxSize()
                            .shared(SharedElement.CARD_LOGO, cardId),
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(surfaceContainer, smallShape)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = state?.cardName.orEmpty(),
                    modifier = Modifier.shared(SharedElement.CARD_NAME, cardId),
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        // A long press edits the content; a tap on a link in it opens the link
        Text(
            text = textWithWebLinks(state?.cardContent.orEmpty()),
            modifier = Modifier
                .padding(vertical = 8.dp)
                .shared(SharedElement.CARD_CONTENT, cardId)
                .fillMaxWidth()
                .background(surfaceContainer, smallShape)
                .combinedClickable(enabled = state != null, onClick = {}, onLongClick = onContentLongClick)
                .padding(4.dp),
            style = MaterialTheme.typography.bodyLarge,
            minLines = 4,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (state != null) {
            val noCategory = state.cardCategory.isEmpty()
            Text(
                text = if (noCategory) stringResource(R.string.card_display_no_category) else state.cardCategory,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .shared(SharedElement.CARD_CATEGORY, cardId)
                    .background(
                        color = if (noCategory) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = smallShape,
                    )
                    .padding(8.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
            // There is nothing to press without a comment: it is added on the card edit screen
            if (state.cardComment.isNotEmpty()) {
                Text(
                    text = state.cardComment,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .shared(SharedElement.CARD_COMMENT, cardId)
                        .fillMaxWidth()
                        .combinedClickable(onClick = {}, onLongClick = onCommentLongClick)
                        .padding(4.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CardDisplayContentLightPreview() {
    CardholderTheme(darkTheme = false) { CardDisplayPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardDisplayContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CardDisplayPreviewContent(category = "") }
}

@Composable
private fun CardDisplayPreviewContent(category: String = "Shops") {
    CardDisplayContent(
        cardId = 0,
        state = CardDisplayState.Success(
            barcodeFile = null,
            cardCategory = category,
            cardLogo = null,
            cardName = "Coffee shop",
            cardContent = "5901234123457\nexample.com",
            cardComment = "Ask for a free refill",
            cardColor = 0xFF66BB6A.toInt(),
        ),
        snackbarHostState = remember { SnackbarHostState() },
        onBarcodeClick = {},
        onShareClick = {},
        onShortcutClick = {},
        onDeleteClick = {},
        onContentLongClick = {},
        onCommentLongClick = {},
        onEditClick = {},
    )
}
