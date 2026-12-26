package my.cardholder.ui.category.delete

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.category.delete.DeleteCategoryState.Companion.getTitleText
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle
import my.cardholder.util.ext.asString

@Composable
fun DeleteCategorySheet(viewModel: DeleteCategoryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeleteCategoryContent(
        state = state,
        onDeleteConfirmationButtonClick = viewModel::onDeleteConfirmationButtonClicked,
    )
}

@Composable
private fun DeleteCategoryContent(
    state: DeleteCategoryState,
    onDeleteConfirmationButtonClick: () -> Unit,
) {
    BottomSheetColumn {
        BottomSheetTitle(text = state.getTitleText().asString())
        BottomSheetButton(
            text = stringResource(R.string.delete_category_dialog_button_text),
            iconRes = R.drawable.ic_delete,
            onClick = onDeleteConfirmationButtonClick,
            textColor = MaterialTheme.colorScheme.error,
            iconTint = MaterialTheme.colorScheme.error,
        )
    }
}

@Preview(name = "Light")
@Composable
private fun DeleteCategoryContentLightPreview() {
    CardholderTheme(darkTheme = false) { DeleteCategoryPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun DeleteCategoryContentDarkPreview() {
    CardholderTheme(darkTheme = true) { DeleteCategoryPreviewContent() }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun DeleteCategoryPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        DeleteCategoryContent(
            state = DeleteCategoryState(categoryName = "Groceries"),
            onDeleteConfirmationButtonClick = {},
        )
    }
}
