package my.cardholder.ui.info

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle

@Composable
fun InfoSheet(viewModel: InfoViewModel) {
    val dialogTitle by viewModel.dialogTitle.collectAsStateWithLifecycle()
    InfoContent(
        dialogTitle = dialogTitle,
        onSupportedFormatsButtonClick = viewModel::onSupportedFormatsButtonClicked,
        onPrivacyPolicyButtonClick = viewModel::onPrivacyPolicyButtonClicked,
        onSourceCodeButtonClick = viewModel::onSourceCodeButtonClicked,
        onCopyrightButtonClick = viewModel::onCopyrightButtonClicked,
    )
}

@Composable
private fun InfoContent(
    dialogTitle: String,
    onSupportedFormatsButtonClick: () -> Unit,
    onPrivacyPolicyButtonClick: () -> Unit,
    onSourceCodeButtonClick: () -> Unit,
    onCopyrightButtonClick: () -> Unit,
) {
    BottomSheetColumn {
        BottomSheetTitle(
            text = dialogTitle,
            iconRes = R.mipmap.ic_midnight,
        )
        BottomSheetButton(
            text = stringResource(R.string.info_dialog_supported_formats_button_text),
            iconRes = R.drawable.ic_qr_code,
            onClick = onSupportedFormatsButtonClick,
        )
        BottomSheetButton(
            text = stringResource(R.string.info_dialog_policy_button_text),
            iconRes = R.drawable.ic_policy,
            onClick = onPrivacyPolicyButtonClick,
        )
        BottomSheetButton(
            text = stringResource(R.string.info_dialog_source_code_button_text),
            iconRes = R.drawable.ic_source_code,
            onClick = onSourceCodeButtonClick,
        )
        BottomSheetButton(
            text = stringResource(R.string.info_dialog_copyright_button_text),
            iconRes = R.drawable.ic_copyright,
            onClick = onCopyrightButtonClick,
        )
    }
}

@Preview(name = "Light")
@Composable
private fun InfoContentLightPreview() {
    CardholderTheme(darkTheme = false) { InfoPreviewContent() }
}

@Preview(name = "Dark")
@Composable
private fun InfoContentDarkPreview() {
    CardholderTheme(darkTheme = true) { InfoPreviewContent() }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun InfoPreviewContent() {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        InfoContent(
            dialogTitle = "MyCardholder v1.2.0\nGooglePlay, MidnightDev, 2026",
            onSupportedFormatsButtonClick = {},
            onPrivacyPolicyButtonClick = {},
            onSourceCodeButtonClick = {},
            onCopyrightButtonClick = {},
        )
    }
}
