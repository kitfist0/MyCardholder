package my.cardholder.ui.card.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import my.cardholder.BuildConfig
import my.cardholder.R
import my.cardholder.theme.CardholderTheme
import my.cardholder.ui.card.backup.CardBackupState.Companion.currentlyInProgress
import my.cardholder.ui.common.BottomSheetButton
import my.cardholder.ui.common.BottomSheetColumn
import my.cardholder.ui.common.BottomSheetTitle
import my.cardholder.ui.navigation.BottomSheetDismissRequestEffect

private const val EXPORTED_FILE_NAME = BuildConfig.APP_NAME + "Backup.csv"
private const val MIME_TYPE = "*/*"

@Composable
fun CardBackupSheet(viewModel: CardBackupViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BottomSheetDismissRequestEffect(onDismissRequest = viewModel::onDialogDismiss)
    val contentResolver = LocalContext.current.contentResolver
    val backupFileExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(MIME_TYPE)
    ) { uri ->
        viewModel.onBackupFileExportResult(uri?.let { contentResolver.openOutputStream(it) })
    }
    val backupFileImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        viewModel.onBackupFileImportResult(uri?.let { contentResolver.openInputStream(it) })
    }

    LaunchedEffect(state.launchBackupFileExport, state.launchBackupFileImport) {
        if (state.launchBackupFileExport) {
            backupFileExportLauncher.launch(EXPORTED_FILE_NAME)
            viewModel.onBackupFileExportLaunched()
        } else if (state.launchBackupFileImport) {
            backupFileImportLauncher.launch(MIME_TYPE)
            viewModel.onBackupFileImportLaunched()
        }
    }

    CardBackupContent(
        state = state,
        onExportClick = viewModel::onExportCardsButtonClicked,
        onImportClick = viewModel::onImportCardsButtonClicked,
        onSyncClick = viewModel::onSyncCardsButtonClicked,
    )
}

@Composable
private fun CardBackupContent(
    state: CardBackupState,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onSyncClick: () -> Unit,
) {
    val inProgress = state.currentlyInProgress()
    BottomSheetColumn {
        BottomSheetTitle(text = stringResource(state.titleRes))
        // The indicator keeps its place while hidden, so the buttons do not jump when it appears
        LinearProgressIndicator(
            progress = { (state.progressPercentage ?: 0) / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.bottom_sheet_view_padding))
                .alpha(if (inProgress) 1f else 0f),
        )
        Spacer(Modifier.height(4.dp))
        if (state.exportCardsButtonIsVisible) {
            BottomSheetButton(
                text = stringResource(R.string.card_backup_dialog_export_button_text),
                iconRes = R.drawable.ic_export,
                onClick = onExportClick,
                enabled = !inProgress,
            )
        }
        if (state.importCardsButtonIsVisible) {
            BottomSheetButton(
                text = stringResource(R.string.card_backup_dialog_import_button_text),
                iconRes = R.drawable.ic_import,
                onClick = onImportClick,
                enabled = !inProgress,
            )
        }
        if (state.syncCardsButtonIsVisible) {
            BottomSheetButton(
                text = stringResource(R.string.card_backup_dialog_sync_cards_button_text),
                iconRes = R.drawable.ic_cloud,
                onClick = onSyncClick,
                enabled = !inProgress,
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun CardBackupContentLightPreview() {
    CardholderTheme(darkTheme = false) {
        CardBackupPreviewContent(titleRes = R.string.card_backup_dialog_default_title, progressPercentage = null)
    }
}

@Preview(name = "Dark, importing")
@Composable
private fun CardBackupContentDarkPreview() {
    CardholderTheme(darkTheme = true) {
        CardBackupPreviewContent(titleRes = R.string.card_backup_dialog_import_progress_title, progressPercentage = 60)
    }
}

/** The sheet background of the Material bottom sheet */
@Composable
private fun CardBackupPreviewContent(titleRes: Int, progressPercentage: Int?) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        CardBackupContent(
            state = CardBackupState(
                titleRes = titleRes,
                progressPercentage = progressPercentage,
                exportCardsButtonIsVisible = true,
                importCardsButtonIsVisible = true,
                syncCardsButtonIsVisible = true,
                launchBackupFileExport = false,
                launchBackupFileImport = false,
            ),
            onExportClick = {},
            onImportClick = {},
            onSyncClick = {},
        )
    }
}
