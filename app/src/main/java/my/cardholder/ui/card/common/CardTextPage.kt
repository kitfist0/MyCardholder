package my.cardholder.ui.card.common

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
import androidx.compose.runtime.remember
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
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.FocusWhenShownEffect
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared

/**
 * A page for editing one text of a card, such as its content or comment: the text fills the screen,
 * and the OK button saves it.
 *
 * @param isLoaded whether the text is loaded; the keyboard opens once it is
 * @param sharedElement the element of the text on the screens that open the page, which moves
 * into the page, shared by the card of [cardId]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardTextPage(
    title: String,
    textState: TextFieldState,
    isLoaded: Boolean,
    snackbarHostState: SnackbarHostState,
    onOkClick: () -> Unit,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    sharedElement: SharedElement? = null,
    cardId: Long = 0,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(title) })
        },
        snackbarHost = {
            // Errors are shown while typing, so above the keyboard; the Scaffold already keeps it above the system bars
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
            )
        },
    ) { innerPadding ->
        val focusRequester = remember { FocusRequester() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // The text and the button stay above the keyboard
                .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.systemBars)),
        ) {
            // A plain page for the text, without the box of a text field, as in the XML screens
            TextField(
                state = textState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (sharedElement != null) Modifier.shared(sharedElement, cardId) else Modifier)
                    .focusRequester(focusRequester),
                enabled = isLoaded,
                keyboardOptions = KeyboardOptions(capitalization = capitalization),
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
        // The keyboard opens right away, as the text is what the page is for
        FocusWhenShownEffect(focusRequester, enabled = isLoaded)
    }
}

@Preview(name = "Light")
@Composable
private fun CardTextPageLightPreview() {
    CardholderTheme(darkTheme = false) { CardTextPagePreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CardTextPageDarkPreview() {
    CardholderTheme(darkTheme = true) { CardTextPagePreviewContent() }
}

@Composable
private fun CardTextPagePreviewContent() {
    CardTextPage(
        title = "Editing card text",
        textState = rememberTextFieldState("Some text of a card"),
        isLoaded = true,
        snackbarHostState = remember { SnackbarHostState() },
        onOkClick = {},
    )
}
