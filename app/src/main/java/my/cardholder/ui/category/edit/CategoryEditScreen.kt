package my.cardholder.ui.category.edit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.FocusWhenShownEffect
import my.cardholder.ui.navigation.SharedElement
import my.cardholder.ui.navigation.shared

/** Time for the keyboard to hide, so a bottom sheet opened after it is laid out without the keyboard */
private const val KEYBOARD_HIDE_DELAY_MS = 180L

@OptIn(ExperimentalLayoutApi::class)
/** @param categoryId the category of the screen, whose name moves from the category list that opens it */
@Composable
fun CategoryEditScreen(
    viewModel: CategoryEditViewModel,
    snackbarHostState: SnackbarHostState,
    categoryId: Long,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // The typed name lives here, as the text field needs it synchronously; the view model gets every change
    val categoryNameState = rememberTextFieldState()
    var isCategoryNameSet by rememberSaveable { mutableStateOf(false) }
    val loadedState = state as? CategoryEditState.Success
    LaunchedEffect(loadedState) {
        if (loadedState != null && !isCategoryNameSet) {
            categoryNameState.setTextAndPlaceCursorAtEnd(loadedState.categoryName)
            isCategoryNameSet = true
        }
    }
    LaunchedEffect(categoryNameState) {
        snapshotFlow { categoryNameState.text.toString() }
            .collect { viewModel.onCategoryNameChanged(it) }
    }

    val isImeVisible = WindowInsets.isImeVisible
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    CategoryEditContent(
        state = state,
        categoryId = categoryId,
        categoryNameState = categoryNameState,
        snackbarHostState = snackbarHostState,
        onDeleteButtonClick = {
            scope.launch {
                if (isImeVisible) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    delay(KEYBOARD_HIDE_DELAY_MS)
                }
                viewModel.onDeleteButtonClicked()
            }
        },
        onOkClick = viewModel::onOkFabClicked,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryEditContent(
    state: CategoryEditState,
    categoryId: Long,
    categoryNameState: TextFieldState,
    snackbarHostState: SnackbarHostState,
    onDeleteButtonClick: () -> Unit,
    onOkClick: () -> Unit,
) {
    val loadedState = state as? CategoryEditState.Success
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(loadedState?.titleRes ?: R.string.category_edit_category_toolbar_title))
                },
                actions = {
                    if (loadedState?.isNewCategory == false) {
                        IconButton(onClick = onDeleteButtonClick) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = stringResource(R.string.category_edit_delete_menu_item_title),
                            )
                        }
                    }
                },
            )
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
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                state = categoryNameState,
                modifier = Modifier
                    .padding(8.dp)
                    .shared(SharedElement.CATEGORY_NAME, categoryId)
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                enabled = loadedState != null,
                label = { Text(stringResource(R.string.category_edit_category_name_hint)) },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onOkClick() },
            )
            // Not in the Scaffold's slot, which would lift the snackbar above it even while the keyboard hides it
            FloatingActionButton(
                onClick = onOkClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(32.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_done),
                    contentDescription = null,
                )
            }
        }
        // The keyboard opens right away, as the name is what this screen is for
        FocusWhenShownEffect(focusRequester, enabled = loadedState != null)
    }
}

@Preview(name = "Light")
@Composable
private fun CategoryEditContentLightPreview() {
    CardholderTheme(darkTheme = false) { CategoryEditPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun CategoryEditContentDarkPreview() {
    CardholderTheme(darkTheme = true) { CategoryEditPreviewContent() }
}

@Composable
private fun CategoryEditPreviewContent() {
    CategoryEditContent(
        categoryId = 0,
        state = CategoryEditState.Success(
            titleRes = R.string.category_edit_category_toolbar_title,
            isNewCategory = false,
            categoryName = "Groceries",
        ),
        categoryNameState = rememberTextFieldState("Groceries"),
        snackbarHostState = remember { SnackbarHostState() },
        onDeleteButtonClick = {},
        onOkClick = {},
    )
}
