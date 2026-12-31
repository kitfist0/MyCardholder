package my.cardholder.ui.card.content

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.common.CardTextPage
import my.cardholder.ui.navigation.SharedElement

/** @param cardId the card of the screen, whose content moves from the screen that opens it */
@Composable
fun CardContentScreen(
    viewModel: CardContentViewModel,
    snackbarHostState: SnackbarHostState,
    cardId: Long,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The typed content lives here, as the text field needs it synchronously; the view model gets every change
    val contentState = rememberTextFieldState()
    var isContentSet by rememberSaveable { mutableStateOf(false) }
    val loadedState = state as? CardContentState.Success
    LaunchedEffect(loadedState) {
        if (loadedState != null && !isContentSet) {
            contentState.setTextAndPlaceCursorAtEnd(loadedState.cardContent)
            isContentSet = true
        }
    }
    LaunchedEffect(contentState) {
        snapshotFlow { contentState.text.toString() }
            .collect { viewModel.onCardContentTextChanged(it) }
    }

    // Leaving the screen saves the content, as the OK button does
    BackHandler(onBack = viewModel::onBackPressed)

    CardContentContent(
        state = state,
        cardId = cardId,
        contentState = contentState,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkFabClicked,
    )
}

@Composable
private fun CardContentContent(
    state: CardContentState,
    cardId: Long,
    contentState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
) {
    CardTextPage(
        title = stringResource(R.string.card_content_title),
        textState = contentState,
        isLoaded = state is CardContentState.Success,
        snackbarHostState = snackbarHostState,
        onOkClick = onOkClick,
        sharedElement = SharedElement.CARD_CONTENT,
        cardId = cardId,
    )
}

@Preview(name = "Light")
@Composable
private fun CardContentContentLightPreview() {
    CardholderTheme(darkTheme = false) { CardContentPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardContentContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CardContentPreviewContent() }
}

@Composable
private fun CardContentPreviewContent() {
    val content = "5901234123457"
    CardContentContent(
        cardId = 0,
        state = CardContentState.Success(content),
        contentState = rememberTextFieldState(content),
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
