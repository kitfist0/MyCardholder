package my.cardholder.ui.card.backup

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import my.cardholder.R
import my.cardholder.data.BackupRepository
import my.cardholder.data.SettingsRepository
import my.cardholder.data.model.BackupError
import my.cardholder.data.model.BackupOperationType
import my.cardholder.data.model.BackupResult
import my.cardholder.ui.base.BaseEvent
import my.cardholder.ui.navigation.CloudLoginRoute
import my.cardholder.util.Text
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CardBackupViewModelTest {

    private val backupRepository = mockk<BackupRepository>()
    private val settingsRepository = mockk<SettingsRepository>()
    private val fileUri = "content://backups/cards.csv"
    private val hasCardsToExport = MutableStateFlow(true)
    private val cloudSyncEnabled = MutableStateFlow(false)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { settingsRepository.cloudSyncEnabled } returns cloudSyncEnabled
        every { backupRepository.hasCardsToExport } returns hasCardsToExport
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `import errors are shown as localized messages`() = runTest {
        val expectedMessages = mapOf(
            BackupError.NOT_BACKUP_FILE to R.string.card_backup_dialog_not_backup_file_error_message,
            BackupError.NEWER_BACKUP_VERSION to R.string.card_backup_dialog_newer_version_error_message,
            BackupError.NO_CARDS to R.string.card_backup_dialog_no_cards_error_message,
            BackupError.NO_CARDS_TO_EXPORT to R.string.card_backup_dialog_no_cards_to_export_error_message,
            BackupError.DAMAGED_BACKUP_FILE to R.string.card_backup_dialog_damaged_file_error_message,
            BackupError.OPERATION_FAILED to R.string.card_backup_dialog_operation_failed_error_message,
        )
        expectedMessages.forEach { (error, messageRes) ->
            assertEquals(
                listOf(BaseEvent.ToastMessage(Text.Resource(messageRes))),
                importEvents(BackupResult.Error(error)),
            )
        }
    }

    @Test
    fun `failed operation shows its details`() = runTest {
        assertEquals(
            listOf(
                BaseEvent.ToastMessage(
                    Text.ResourceAndParams(
                        R.string.card_backup_dialog_operation_failed_with_details_error_message,
                        listOf("Disk is full"),
                    )
                )
            ),
            importEvents(BackupResult.Error(BackupError.OPERATION_FAILED, "Disk is full")),
        )
    }

    @Test
    fun `import with skipped cards shows their number and closes dialog`() = runTest {
        assertEquals(
            listOf(
                BaseEvent.ToastMessage(
                    Text.ResourceAndParams(
                        R.string.card_backup_dialog_import_completed_with_skipped_cards_message,
                        listOf(2),
                    )
                ),
                BaseEvent.NavigateUp,
            ),
            importEvents(BackupResult.Success(BackupOperationType.IMPORT, numOfSkippedCards = 2)),
        )
    }

    @Test
    fun `import without skipped cards shows completed message and closes dialog`() = runTest {
        assertEquals(
            listOf(
                BaseEvent.ToastMessage(Text.Resource(R.string.card_backup_dialog_import_completed_message)),
                BaseEvent.NavigateUp,
            ),
            importEvents(BackupResult.Success(BackupOperationType.IMPORT)),
        )
    }

    @Test
    fun `export button is shown only when there are cards to export`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)
        assertTrue(viewModel.state.value.exportCardsButtonIsVisible)

        hasCardsToExport.value = false
        assertFalse(viewModel.state.value.exportCardsButtonIsVisible)

        hasCardsToExport.value = true
        assertTrue(viewModel.state.value.exportCardsButtonIsVisible)
    }

    @Test
    fun `export button is hidden when only import is offered`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = true)

        assertFalse(viewModel.state.value.exportCardsButtonIsVisible)
    }

    @Test
    fun `finished operation keeps buttons hidden by cards and settings`() = runTest {
        cloudSyncEnabled.value = true
        hasCardsToExport.value = false
        every { backupRepository.importFromBackupFile(fileUri) } returns
                flowOf(BackupResult.Error(BackupError.NOT_BACKUP_FILE))
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onBackupFileImportResult(fileUri)

        assertFalse(viewModel.state.value.syncCardsButtonIsVisible)
        assertFalse(viewModel.state.value.exportCardsButtonIsVisible)
    }

    @Test
    fun `export click opens file creation once`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onExportCardsButtonClicked()
        assertTrue(viewModel.state.value.launchBackupFileExport)

        viewModel.onBackupFileExportLaunched()
        assertFalse(viewModel.state.value.launchBackupFileExport)
    }

    @Test
    fun `import click opens file selection once`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onImportCardsButtonClicked()
        assertTrue(viewModel.state.value.launchBackupFileImport)

        viewModel.onBackupFileImportLaunched()
        assertFalse(viewModel.state.value.launchBackupFileImport)
    }

    @Test
    fun `canceled file selection starts no operation`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onBackupFileImportResult(null)
        viewModel.onBackupFileExportResult(null)

        verify(exactly = 0) { backupRepository.importFromBackupFile(any()) }
        verify(exactly = 0) { backupRepository.exportToBackupFile(any()) }
        assertEquals(R.string.card_backup_dialog_default_title, viewModel.state.value.titleRes)
    }

    @Test
    fun `import progress is shown with its title`() = runTest {
        every { backupRepository.importFromBackupFile(fileUri) } returns flowOf(BackupResult.Progress(40))
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onBackupFileImportResult(fileUri)

        assertEquals(R.string.card_backup_dialog_import_progress_title, viewModel.state.value.titleRes)
        assertEquals(40, viewModel.state.value.progressPercentage)
    }

    @Test
    fun `export progress of the chosen file is shown with its title`() = runTest {
        every { backupRepository.exportToBackupFile(fileUri) } returns flowOf(BackupResult.Progress(60))
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.onBackupFileExportResult(fileUri)

        assertEquals(R.string.card_backup_dialog_export_progress_title, viewModel.state.value.titleRes)
        assertEquals(60, viewModel.state.value.progressPercentage)
    }

    @Test
    fun `sync click opens cloud login`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.baseEvents.test {
            viewModel.onSyncCardsButtonClicked()

            assertEquals(BaseEvent.Navigate(CloudLoginRoute), awaitItem())
        }
    }

    @Test
    fun `closing dialog during operation shows it is canceled`() = runTest {
        every { backupRepository.importFromBackupFile(fileUri) } returns flowOf(BackupResult.Progress(40))
        val viewModel = createViewModel(showOnlyImportButtons = false)
        viewModel.onBackupFileImportResult(fileUri)

        viewModel.baseEvents.test {
            viewModel.onDialogDismiss()

            assertEquals(
                BaseEvent.ToastMessage(Text.Resource(R.string.card_backup_dialog_operation_canceled_message)),
                awaitItem(),
            )
        }
    }

    @Test
    fun `closing dialog without operation shows nothing`() = runTest {
        val viewModel = createViewModel(showOnlyImportButtons = false)

        viewModel.baseEvents.test {
            viewModel.onDialogDismiss()

            expectNoEvents()
        }
    }

    private fun createViewModel(showOnlyImportButtons: Boolean) = CardBackupViewModel(
        backupRepository,
        SavedStateHandle(mapOf("showOnlyImportButtons" to showOnlyImportButtons)),
        settingsRepository,
    )

    private suspend fun importEvents(result: BackupResult): List<BaseEvent> {
        every { backupRepository.importFromBackupFile(fileUri) } returns flowOf(result)
        val viewModel = createViewModel(showOnlyImportButtons = true)
        val events = mutableListOf<BaseEvent>()
        viewModel.baseEvents.test {
            viewModel.onBackupFileImportResult(fileUri)
            events.add(awaitItem())
            if (result is BackupResult.Success) events.add(awaitItem())
            expectNoEvents()
        }
        return events
    }
}
