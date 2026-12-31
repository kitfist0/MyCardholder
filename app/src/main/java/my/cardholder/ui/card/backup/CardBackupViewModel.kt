package my.cardholder.ui.card.backup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import my.cardholder.R
import my.cardholder.data.BackupRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.BackupError
import my.cardholder.data.model.BackupOperationType
import my.cardholder.data.model.BackupResult
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.card.backup.CardBackupState.Companion.currentlyInProgress
import my.cardholder.ui.navigation.CardBackupRoute
import my.cardholder.ui.navigation.CloudLoginRoute
import my.cardholder.ui.navigation.argument
import my.cardholder.util.Text

@HiltViewModel
class CardBackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    savedStateHandle: SavedStateHandle,
    settingsRepository: SettingsRepository,
) : BaseViewModel() {

    private val showOnlyImportButtons = savedStateHandle.argument(CardBackupRoute::showOnlyImportButtons, false)

    private val defaultState = CardBackupState(
        titleRes = if (showOnlyImportButtons) {
            R.string.card_backup_dialog_import_title
        } else {
            R.string.card_backup_dialog_default_title
        },
        progressPercentage = null,
        // Shown once it's known that there are cards to export
        exportCardsButtonIsVisible = false,
        importCardsButtonIsVisible = true,
        syncCardsButtonIsVisible = true,
        launchBackupFileExport = false,
        launchBackupFileImport = false,
    )

    private val _state = MutableStateFlow(defaultState)
    val state = _state.asStateFlow()

    init {
        settingsRepository.cloudSyncEnabled
            .onEach { isEnabled ->
                _state.update { it.copy(syncCardsButtonIsVisible = !isEnabled) }
            }
            .launchIn(viewModelScope)

        backupRepository.hasCardsToExport
            .onEach { hasCards ->
                _state.update { it.copy(exportCardsButtonIsVisible = !showOnlyImportButtons && hasCards) }
            }
            .launchIn(viewModelScope)
    }

    fun onDialogDismiss() {
        if (_state.value.currentlyInProgress()) {
            showToast(Text.Resource(R.string.card_backup_dialog_operation_canceled_message))
        }
    }

    fun onExportCardsButtonClicked() {
        _state.update { it.copy(launchBackupFileExport = true) }
    }

    fun onBackupFileExportLaunched() {
        _state.update { it.copy(launchBackupFileExport = false) }
    }

    /** [fileUri] is null when no file was chosen */
    fun onBackupFileExportResult(fileUri: String?) {
        fileUri ?: return
        backupRepository.exportToBackupFile(fileUri)
            .onStart {
                _state.update { it.copy(titleRes = R.string.card_backup_dialog_export_progress_title) }
            }
            .onEach { onEachBackupResult(it) }
            .launchIn(viewModelScope)
    }

    fun onImportCardsButtonClicked() {
        _state.update { it.copy(launchBackupFileImport = true) }
    }

    fun onSyncCardsButtonClicked() {
        navigate(CloudLoginRoute)
    }

    fun onBackupFileImportLaunched() {
        _state.update { it.copy(launchBackupFileImport = false) }
    }

    /** [fileUri] is null when no file was chosen */
    fun onBackupFileImportResult(fileUri: String?) {
        fileUri ?: return
        backupRepository.importFromBackupFile(fileUri)
            .onStart {
                _state.update { it.copy(titleRes = R.string.card_backup_dialog_import_progress_title) }
            }
            .onEach { onEachBackupResult(it) }
            .launchIn(viewModelScope)
    }

    private fun onEachBackupResult(result: BackupResult) {
        when (result) {
            is BackupResult.Error -> {
                resetState()
                showToast(result.toText())
            }

            is BackupResult.Progress -> {
                _state.update { it.copy(progressPercentage = result.percentage) }
            }

            is BackupResult.Success -> {
                resetState()
                showSuccessToast(result.type, result.numOfSkippedCards)
                navigateUp()
            }
        }
    }

    /** Button visibility depends on cards and settings, so it's kept */
    private fun resetState() {
        _state.update { state ->
            defaultState.copy(
                exportCardsButtonIsVisible = state.exportCardsButtonIsVisible,
                syncCardsButtonIsVisible = state.syncCardsButtonIsVisible,
            )
        }
    }

    private fun showSuccessToast(type: BackupOperationType, numOfSkippedCards: Int) {
        val text = when {
            type == BackupOperationType.EXPORT ->
                Text.Resource(R.string.card_backup_dialog_export_completed_message)

            numOfSkippedCards > 0 ->
                Text.ResourceAndParams(
                    R.string.card_backup_dialog_import_completed_with_skipped_cards_message,
                    listOf(numOfSkippedCards),
                )

            else ->
                Text.Resource(R.string.card_backup_dialog_import_completed_message)
        }
        showToast(text)
    }

    private fun BackupResult.Error.toText(): Text {
        return when (error) {
            BackupError.NOT_BACKUP_FILE ->
                Text.Resource(R.string.card_backup_dialog_not_backup_file_error_message)

            BackupError.NEWER_BACKUP_VERSION ->
                Text.Resource(R.string.card_backup_dialog_newer_version_error_message)

            BackupError.NO_CARDS ->
                Text.Resource(R.string.card_backup_dialog_no_cards_error_message)

            BackupError.NO_CARDS_TO_EXPORT ->
                Text.Resource(R.string.card_backup_dialog_no_cards_to_export_error_message)

            BackupError.DAMAGED_BACKUP_FILE ->
                Text.Resource(R.string.card_backup_dialog_damaged_file_error_message)

            BackupError.OPERATION_FAILED ->
                if (details.isNullOrBlank()) {
                    Text.Resource(R.string.card_backup_dialog_operation_failed_error_message)
                } else {
                    Text.ResourceAndParams(
                        R.string.card_backup_dialog_operation_failed_with_details_error_message,
                        listOf(details),
                    )
                }
        }
    }
}
