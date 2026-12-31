package my.cardholder.ui.card.edit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.data.model.LogoSuggestion
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.CardSystemBarsEffect
import my.cardholder.ui.common.BarcodeImage
import my.cardholder.ui.common.rememberLogoBitmap
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared

/** @param cardId the card of the screen, whose elements move from the card screen that opens it */
@Composable
fun CardEditScreen(
    viewModel: CardEditViewModel,
    snackbarHostState: SnackbarHostState,
    cardId: Long,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val loadedState = state as? CardEditState.Success

    // The typed name and logo live here, as text fields need them synchronously; the view model gets every change
    val nameState = rememberTextFieldState()
    val logoState = rememberTextFieldState()
    var areFieldsSet by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(loadedState != null) {
        if (loadedState != null && !areFieldsSet) {
            nameState.setTextAndPlaceCursorAtEnd(loadedState.cardName)
            logoState.setTextAndPlaceCursorAtEnd(loadedState.cardLogo)
            areFieldsSet = true
        }
    }
    // Only once the fields are set: the empty fields before that would erase the name and the logo
    LaunchedEffect(areFieldsSet) {
        if (areFieldsSet) {
            launch { snapshotFlow { nameState.text.toString() }.collect(viewModel::onCardNameChanged) }
            launch { snapshotFlow { logoState.text.toString() }.collect(viewModel::onCardLogoChanged) }
        }
    }

    // The card color lies under the status bar at the top of the screen
    CardSystemBarsEffect(cardColor = loadedState?.cardColor?.let(::parseColor))

    CardEditContent(
        state = state,
        cardId = cardId,
        nameState = nameState,
        logoState = logoState,
        snackbarHostState = snackbarHostState,
        onLogoSuggestionClick = { suggestion ->
            // Like an autocompletion, the suggestion completes the typed name and logo
            nameState.setTextAndPlaceCursorAtEnd(suggestion.name)
            logoState.setTextAndPlaceCursorAtEnd(suggestion.logo)
            viewModel.onLogoSuggestionClicked(suggestion)
        },
        onContentClick = viewModel::onCardContentClicked,
        onScanClick = viewModel::onCardContentScanIconClicked,
        onCategorySelect = viewModel::onCardCategorySelected,
        onCommentClick = viewModel::onCardCommentClicked,
        onColorSelect = viewModel::onCardColorChanged,
        onLogoHelpClick = viewModel::onCardLogoHelpIconClicked,
        onFormatSelect = viewModel::onCardFormatChanged,
        onOkClick = viewModel::onOkFabClicked,
    )
}

@Composable
private fun CardEditContent(
    state: CardEditState,
    cardId: Long,
    nameState: TextFieldState,
    logoState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onLogoSuggestionClick: (LogoSuggestion) -> Unit,
    onContentClick: () -> Unit,
    onScanClick: () -> Unit,
    onCategorySelect: (String?) -> Unit,
    onCommentClick: () -> Unit,
    onColorSelect: (String) -> Unit,
    onLogoHelpClick: () -> Unit,
    onFormatSelect: (String) -> Unit,
    onOkClick: () -> Unit,
) {
    val loadedState = state as? CardEditState.Success
    Scaffold(
        snackbarHost = {
            // Above the keyboard too; the Scaffold already keeps it above the system bars
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
            )
        },
    ) { innerPadding ->
        // The barcode area goes under the status bar, so only the bottom of the padding is kept
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                // The fields and the button stay above the keyboard
                .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                BarcodeArea(loadedState, cardId)
                CardFields(
                    state = loadedState,
                    cardId = cardId,
                    nameState = nameState,
                    logoState = logoState,
                    onLogoSuggestionClick = onLogoSuggestionClick,
                    onContentClick = onContentClick,
                    onScanClick = onScanClick,
                    onCategorySelect = onCategorySelect,
                    onCommentClick = onCommentClick,
                    onColorSelect = onColorSelect,
                    onLogoHelpClick = onLogoHelpClick,
                    onFormatSelect = onFormatSelect,
                )
                // Room to scroll the last field above the button
                Spacer(Modifier.height(96.dp))
            }
            FloatingActionButton(
                onClick = onOkClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(32.dp)
                    .shared(SharedElement.CARD_EDIT_BUTTON, cardId),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_done),
                    contentDescription = stringResource(android.R.string.ok),
                )
            }
        }
    }
}

@Composable
private fun BarcodeArea(state: CardEditState.Success?, cardId: Long) {
    val topInset = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 2f)
            .shared(SharedElement.CARD, cardId)
            .then(if (state != null) Modifier.background(Color(parseColor(state.cardColor))) else Modifier)
            .padding(top = topInset)
            .padding(32.dp),
    ) {
        if (state != null) {
            BarcodeImage(
                barcodeFile = state.barcodeFile,
                modifier = Modifier
                    .fillMaxSize()
                    .shared(SharedElement.CARD_BARCODE, cardId),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardFields(
    state: CardEditState.Success?,
    cardId: Long,
    nameState: TextFieldState,
    logoState: TextFieldState,
    onLogoSuggestionClick: (LogoSuggestion) -> Unit,
    onContentClick: () -> Unit,
    onScanClick: () -> Unit,
    onCategorySelect: (String?) -> Unit,
    onCommentClick: () -> Unit,
    onColorSelect: (String) -> Unit,
    onLogoHelpClick: () -> Unit,
    onFormatSelect: (String) -> Unit,
) {
    val isLoaded = state != null
    val fieldModifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp)
    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            state = nameState,
            modifier = fieldModifier.shared(SharedElement.CARD_NAME, cardId),
            enabled = isLoaded,
            label = { Text(stringResource(R.string.card_edit_name_hint)) },
            isError = state?.cardNameIsEmpty == true,
            supportingText = if (state?.cardNameIsEmpty == true) {
                { Text(stringResource(R.string.card_edit_name_is_empty_error_message)) }
            } else {
                null
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        )
        LogoSuggestions(
            suggestions = state?.logoSuggestions.orEmpty(),
            onSuggestionClick = onLogoSuggestionClick,
        )
        // Edited on its own screen, as the barcode is made of it
        ClickableField(
            value = state?.cardContent.orEmpty(),
            label = stringResource(R.string.card_edit_content_hint),
            enabled = isLoaded,
            onClick = onContentClick,
            modifier = fieldModifier.shared(SharedElement.CARD_CONTENT, cardId),
            trailingIcon = {
                IconButton(onClick = onScanClick, enabled = isLoaded) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu_scan),
                        contentDescription = stringResource(R.string.card_edit_scan_icon_content_description),
                    )
                }
            },
        )
        val noCategoryName = stringResource(R.string.card_edit_no_category)
        DropdownField(
            value = state?.cardCategoryName ?: noCategoryName,
            label = stringResource(R.string.card_edit_category_hint),
            enabled = isLoaded,
            // The item of no category goes first; selected by position, as a category may be named like it
            items = listOf<String?>(null) + state?.cardCategoryNames.orEmpty(),
            itemText = { it ?: noCategoryName },
            onSelect = onCategorySelect,
            modifier = fieldModifier.shared(SharedElement.CARD_CATEGORY, cardId),
        )
        ClickableField(
            value = state?.cardComment.orEmpty(),
            label = stringResource(R.string.card_edit_comment_hint),
            enabled = isLoaded,
            onClick = onCommentClick,
            modifier = fieldModifier.shared(SharedElement.CARD_COMMENT, cardId),
        )
        DropdownField(
            value = state?.cardColor.orEmpty(),
            label = stringResource(R.string.card_edit_color_hint),
            enabled = isLoaded,
            items = state?.cardColors.orEmpty(),
            itemText = { it },
            onSelect = onColorSelect,
            modifier = fieldModifier,
            leadingIcon = state?.let { loaded -> @Composable { ColorSquare(loaded.cardColor, RoundedCornerShape(4.dp)) } },
            itemIcon = { ColorSquare(it, RoundedCornerShape(50)) },
        )
        OutlinedTextField(
            state = logoState,
            modifier = fieldModifier,
            enabled = isLoaded,
            label = { Text(stringResource(R.string.card_edit_logo_hint)) },
            labelPosition = TextFieldLabelPosition.Cutout(isAlwaysMinimized = true),
            leadingIcon = { LogoIcon(logoState.text.toString()) },
            trailingIcon = {
                IconButton(onClick = onLogoHelpClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_help),
                        contentDescription = stringResource(R.string.card_logo_toolbar_title),
                    )
                }
            },
            supportingText = if (state != null && logoState.text.isBlank()) {
                { Text(stringResource(R.string.card_edit_logo_helper_text)) }
            } else {
                null
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
        )
        DropdownField(
            value = state?.barcodeFormatName.orEmpty(),
            label = stringResource(R.string.card_edit_barcode_format_hint),
            enabled = isLoaded,
            items = state?.barcodeFormatNames.orEmpty(),
            itemText = { it },
            onSelect = onFormatSelect,
            modifier = fieldModifier,
        )
    }
}

/** Logos of brands named like the card, offered while it has none */
@Composable
private fun LogoSuggestions(
    suggestions: List<LogoSuggestion>,
    onSuggestionClick: (LogoSuggestion) -> Unit,
) {
    if (suggestions.isEmpty()) {
        return
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(suggestions) { scrollState.scrollTo(0) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        suggestions.forEach { suggestion ->
            // A suggestion without its icon still names the brand, so a failed icon is just left out
            val logo = rememberLogoBitmap(suggestion.logo, size = 24.dp, padding = 1.dp, cornerRadius = 4.dp)
            AssistChip(
                onClick = { onSuggestionClick(suggestion) },
                label = { Text(suggestion.name) },
                leadingIcon = logo?.let { bitmap ->
                    @Composable { Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(24.dp)) }
                },
            )
        }
    }
}

/** The icon of the typed logo link, or a broken image while it isn't a logo */
@Composable
private fun LogoIcon(logoUrl: String) {
    val logo = rememberLogoBitmap(logoUrl, size = 24.dp, padding = 1.dp, cornerRadius = 4.dp)
    val shape = RoundedCornerShape(4.dp)
    if (logo != null) {
        Image(bitmap = logo, contentDescription = null, modifier = Modifier.size(24.dp))
    } else {
        Icon(
            painter = painterResource(R.drawable.ic_broken_img),
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(1.dp),
        )
    }
}

@Composable
private fun ColorSquare(color: String, shape: RoundedCornerShape) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(Color(parseColor(color)), shape),
    )
}

/** A field that is not typed into: a click opens the screen where its value is edited */
@Composable
private fun ClickableField(
    value: String,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val textState = rememberSyncedTextFieldState(value)
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                onClick()
            }
        }
    }
    OutlinedTextField(
        state = textState,
        modifier = modifier,
        enabled = enabled,
        readOnly = true,
        label = { Text(label) },
        labelPosition = TextFieldLabelPosition.Cutout(isAlwaysMinimized = true),
        trailingIcon = trailingIcon,
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
    )
}

/** A field whose value is chosen from [items] */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownField(
    value: String,
    label: String,
    enabled: Boolean,
    items: List<T>,
    itemText: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    itemIcon: (@Composable (T) -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it && enabled },
        modifier = modifier,
    ) {
        OutlinedTextField(
            state = rememberSyncedTextFieldState(value),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
            enabled = enabled,
            readOnly = true,
            label = { Text(label) },
            leadingIcon = leadingIcon,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemText(item), style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    },
                    leadingIcon = itemIcon?.let { icon -> @Composable { icon(item) } },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

/** The state of a read only field showing [value] */
@Composable
private fun rememberSyncedTextFieldState(value: String): TextFieldState {
    val textState = rememberTextFieldState(value)
    LaunchedEffect(value) {
        if (textState.text.toString() != value) {
            textState.setTextAndPlaceCursorAtEnd(value)
        }
    }
    return textState
}

/** The color of the card, or none for a malformed one, as [my.cardholder.data.model.Card.getColorInt] does */
private fun parseColor(color: String): Int {
    return runCatching { color.toColorInt() }.getOrDefault(0)
}

@Preview(name = "Light")
@Composable
private fun CardEditContentLightPreview() {
    CardholderTheme(darkTheme = false) { CardEditPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardEditContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CardEditPreviewContent(name = "") }
}

@Composable
private fun CardEditPreviewContent(name: String = "Coffee shop") {
    CardEditContent(
        cardId = 0,
        state = CardEditState.Success(
            barcodeFile = null,
            cardName = name,
            cardNameIsEmpty = name.isEmpty(),
            cardContent = "5901234123457",
            cardCategoryName = null,
            cardCategoryNames = listOf("Shops"),
            cardComment = "Ask for a free refill",
            cardColor = "#66BB6A",
            cardLogo = "",
            logoSuggestions = listOf(LogoSuggestion("Coffee house", "example.com")),
            barcodeFormatName = "EAN_13",
        ),
        nameState = rememberTextFieldState(name),
        logoState = rememberTextFieldState(),
        snackbarHostState = remember { SnackbarHostState() },
        onLogoSuggestionClick = {},
        onContentClick = {},
        onScanClick = {},
        onCategorySelect = {},
        onCommentClick = {},
        onColorSelect = {},
        onLogoHelpClick = {},
        onFormatSelect = {},
        onOkClick = {},
    )
}
