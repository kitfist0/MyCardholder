package my.cardholder.ui.card.comment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme

@Composable
fun CardCommentScreen(
    viewModel: CardCommentViewModel,
    snackbarHostState: SnackbarHostState,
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
        commentState = commentState,
        snackbarHostState = snackbarHostState,
        onOkClick = viewModel::onOkFabClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CardCommentContent(
    state: CardCommentState,
    commentState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
) {
    val isLoaded = state is CardCommentState.Success
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.card_comment_title)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val focusRequester = remember { FocusRequester() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // The comment and the button stay above the keyboard; the Scaffold already keeps them above the system bars
                .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
        ) {
            // A plain page for the text, without the box of a text field, as in the XML screen
            TextField(
                state = commentState,
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(focusRequester),
                enabled = isLoaded,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    disabledContainerColor = MaterialTheme.colorScheme.background,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                ),
            )
            FloatingActionButton(
                onClick = onOkClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(32.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_done),
                    contentDescription = stringResource(android.R.string.ok),
                )
            }
        }
        // The keyboard opens right away, as the comment is what this screen is for
        LaunchedEffect(isLoaded) {
            if (isLoaded) {
                focusRequester.requestFocus()
            }
        }
    }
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
        state = CardCommentState.Success(comment),
        commentState = rememberTextFieldState(comment),
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
