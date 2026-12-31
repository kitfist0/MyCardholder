package my.cardholder.ui.card.comment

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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.common.CardTextPage
import my.cardholder.ui.navigation.SharedElement

/** @param cardId the card of the screen, whose comment moves from the screen that opens it */
@Composable
fun CardCommentScreen(
    viewModel: CardCommentViewModel,
    snackbarHostState: SnackbarHostState,
    cardId: Long,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The typed comment lives here, as the text field needs it synchronously; the view model gets every change
    val commentState = rememberTextFieldState()
    var isCommentSet by rememberSaveable { mutableStateOf(false) }
    val loadedState = state as? CardCommentState.Success
    LaunchedEffect(loadedState) {
        if (loadedState != null && !isCommentSet) {
            commentState.setTextAndPlaceCursorAtEnd(loadedState.comment)
            isCommentSet = true
        }
    }
    LaunchedEffect(commentState) {
        snapshotFlow { commentState.text.toString() }
            .collect { viewModel.onCardCommentTextChanged(it) }
    }

    // Leaving the screen saves the comment, as the OK button does
    BackHandler(onBack = viewModel::onBackPressed)

    CardCommentContent(
        state = state,
        cardId = cardId,
        commentState = commentState,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkFabClicked,
    )
}

@Composable
private fun CardCommentContent(
    state: CardCommentState,
    cardId: Long,
    commentState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
) {
    CardTextPage(
        title = stringResource(R.string.card_comment_title),
        textState = commentState,
        isLoaded = state is CardCommentState.Success,
        snackbarHostState = snackbarHostState,
        onOkClick = onOkClick,
        sharedElement = SharedElement.CARD_COMMENT,
        cardId = cardId,
        capitalization = KeyboardCapitalization.Sentences,
    )
}

@Preview(name = "Light")
@Composable
private fun CardCommentContentLightPreview() {
    CardholderTheme(darkTheme = false) { CardCommentPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardCommentContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CardCommentPreviewContent() }
}

@Composable
private fun CardCommentPreviewContent() {
    val comment = "Discount on Fridays.\nAsk for the bonus points at the counter."
    CardCommentContent(
        cardId = 0,
        state = CardCommentState.Success(comment),
        commentState = rememberTextFieldState(comment),
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
