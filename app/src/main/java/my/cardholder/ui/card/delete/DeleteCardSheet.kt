package my.cardholder.ui.card.delete

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.delete.DeleteCardState.Companion.getTitleText
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle
import my.cardholder.util.ext.asString

@Composable
fun DeleteCardSheet(viewModel: DeleteCardViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeleteCardContent(
        state = state,
        onDeleteConfirmationButtonClick = viewModel::onDeleteConfirmationButtonClicked,
    )
}

@Composable
private fun DeleteCardContent(
    state: DeleteCardState,
    onDeleteConfirmationButtonClick: () -> Unit,
) {
    BottomSheetColumn {
        BottomSheetTitle(text = state.getTitleText().asString())
        BottomSheetButton(
            text = stringResource(R.string.delete_card_dialog_button_text),
            iconRes = R.drawable.ic_delete,
            onClick = onDeleteConfirmationButtonClick,
            textColor = MaterialTheme.colorScheme.error,
            iconTint = MaterialTheme.colorScheme.error,
        )
    }
}

@Preview(name = "Light")
@Composable
private fun DeleteCardContentLightPreview() {
    CardholderTheme(darkTheme = false) { DeleteCardPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun DeleteCardContentDarkPreview() {
    CardholderTheme(darkTheme = true) { DeleteCardPreviewContent() }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun DeleteCardPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        DeleteCardContent(
            state = DeleteCardState(cardName = "Coffee shop"),
            onDeleteConfirmationButtonClick = {},
        )
    }
}
