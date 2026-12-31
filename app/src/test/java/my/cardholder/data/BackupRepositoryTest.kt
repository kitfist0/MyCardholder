package my.cardholder.data

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import my.cardholder.data.model.*
import my.cardholder.util.DocumentStreamOpener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException

private const val FILE_URI = "content://backups/cards.csv"

@OptIn(ExperimentalCoroutinesApi::class)
class BackupRepositoryTest {

    private val cardRepository = mockk<CardRepository>()
    private val categoryRepository = mockk<CategoryRepository>()
    private val documentStreamOpener = mockk<DocumentStreamOpener>()
    private val backupRepository = BackupRepository(cardRepository, categoryRepository, documentStreamOpener)

    @Test
    fun `success export to backup file`() = runTest {
        val card = Card(
            id = 1,
            name = "Test Card",
            position = 0,
            content = "Test Content",
            color = "#FFFFFF",
            format = SupportedFormat.QR_CODE,
            path = null,
            changedAt = 0,
            isPinned = false,
            logo = "test_logo",
            comment = "test_comment"
        )
        val category = Category(id = 1, name = "Test Category")
        val cardsAndCategories = listOf(CardAndCategory(card, category))

        every { cardRepository.cardsAndCategories } returns flowOf(cardsAndCategories)

        val outputStream = ByteArrayOutputStream()
        backupRepository.exportToBackupStream(outputStream).test {
            // Since there is only one card, it should emit Success directly (current == total)
            val result = awaitItem()
            assertTrue(result is BackupResult.Success)
            assertEquals(BackupOperationType.EXPORT, (result as BackupResult.Success).type)
            awaitComplete()
        }

        val writtenContent = outputStream.toString()
        assertTrue(writtenContent.startsWith(BackupRepository.CSV_SCHEME_VERSION.toString()))
        assertTrue(writtenContent.contains("Test Card"))
        assertTrue(writtenContent.contains("Test Category"))
        assertTrue(writtenContent.contains("Test Content"))
        assertTrue(writtenContent.contains("test_logo"))
        assertTrue(writtenContent.contains("test_comment"))
    }

    @Test
    fun `success import from backup file`() = runTest {
        // row: name, category, content, color, format, logo, position, comment
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION}\n\"Test Card\",\"Test Category\",\"Test Content\",\"#FFFFFF\",\"QR_CODE\",\"test_logo\",\"7\",\"test_comment\"\n"
        val inputStream = ByteArrayInputStream(csvContent.toByteArray())

        coEvery { cardRepository.isCardWithSuchDataExists(any(), any(), any()) } returns false
        coEvery { categoryRepository.upsertCategoryIfCategoryNameIsNew(categoryName = any()) } returns 10L
        coEvery { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) } returns 1L

        backupRepository.importFromBackupStream(inputStream).test {
            val result = awaitItem()
            assertTrue(result is BackupResult.Success)
            assertEquals(BackupOperationType.IMPORT, (result as BackupResult.Success).type)
            awaitComplete()
        }

        coVerify {
            cardRepository.insertNewCard(
                name = "Test Card",
                position = null,
                logo = "test_logo",
                categoryId = 10L,
                content = "Test Content",
                color = "#FFFFFF",
                comment = "test_comment",
                format = SupportedFormat.QR_CODE
            )
        }
    }

    @Test
    fun `backup of newer scheme version returns newer version error when importing`() = runTest {
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION + 1}\n\"Card\",\"Cat\",\"Cont\",\"Col\",\"QR_CODE\",\"\",\"0\",\"\"\n"

        assertImportError(csvContent, BackupError.NEWER_BACKUP_VERSION)
    }

    @Test
    fun `file of another kind returns not backup file error when importing`() = runTest {
        assertImportError("Name,Phone\nJohn,123\n", BackupError.NOT_BACKUP_FILE)
        assertImportError("0\n\"Card\",\"\",\"123\",\"#FFFFFF\",\"QR_CODE\"\n", BackupError.NOT_BACKUP_FILE)
        assertImportError("", BackupError.NOT_BACKUP_FILE)
    }

    @Test
    fun `backup without cards returns no cards error when importing`() = runTest {
        assertImportError("${BackupRepository.CSV_SCHEME_VERSION}\n", BackupError.NO_CARDS)
    }

    @Test
    fun `backup with only damaged cards returns damaged file error when importing`() = runTest {
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION}\n" +
                "\"Card\",\"\",\"123\",\"#FFFFFF\",\"UNKNOWN_FORMAT\",\"\",\"0\",\"\"\n"

        assertImportError(csvContent, BackupError.DAMAGED_BACKUP_FILE)
        coVerify(exactly = 0) { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `damaged cards are skipped and counted when importing`() = runTest {
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION}\n" +
                "\"Good\",\"\",\"123\",\"#FFFFFF\",\"QR_CODE\",\"\",\"0\",\"\"\n" +
                "\"Unknown format\",\"\",\"456\",\"#FFFFFF\",\"UNKNOWN_FORMAT\",\"\",\"1\",\"\"\n" +
                "\"No content\",\"\",\"\",\"#FFFFFF\",\"QR_CODE\",\"\",\"2\",\"\"\n"
        coEvery { cardRepository.isCardWithSuchDataExists(any(), any(), any()) } returns false
        coEvery { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) } returns 1L

        backupRepository.importFromBackupStream(csvContent.byteInputStream()).test {
            assertEquals(BackupResult.Success(BackupOperationType.IMPORT, numOfSkippedCards = 2), awaitItem())
            awaitComplete()
        }

        coVerify(exactly = 1) { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) }
        coVerify { cardRepository.insertNewCard(name = "Good", any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `imported cards are added after existing cards in their backup order`() = runTest {
        // Exported files list cards from the last one to the first one
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION}\n" +
                "\"Third\",\"\",\"3\",\"#FFFFFF\",\"QR_CODE\",\"\",\"2\",\"\"\n" +
                "\"First\",\"\",\"1\",\"#FFFFFF\",\"QR_CODE\",\"\",\"0\",\"\"\n" +
                "\"Second\",\"\",\"2\",\"#FFFFFF\",\"QR_CODE\",\"\",\"1\",\"\"\n"
        coEvery { cardRepository.isCardWithSuchDataExists(any(), any(), any()) } returns false
        coEvery { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) } returns 1L

        backupRepository.importFromBackupStream(csvContent.byteInputStream()).test {
            awaitItem()
            awaitItem()
            assertEquals(BackupResult.Success(BackupOperationType.IMPORT), awaitItem())
            awaitComplete()
        }

        // Without a position, each card gets the one after the last existing card
        coVerifyOrder {
            cardRepository.insertNewCard(name = "First", position = null, any(), any(), any(), any(), any(), any())
            cardRepository.insertNewCard(name = "Second", position = null, any(), any(), any(), any(), any(), any())
            cardRepository.insertNewCard(name = "Third", position = null, any(), any(), any(), any(), any(), any())
        }
    }

    @Test
    fun `cards of first scheme version are imported`() = runTest {
        val csvContent = "1\n\"Old card\",\"\",\"123\",\"#FFFFFF\",\"EAN_13\"\n"
        coEvery { cardRepository.isCardWithSuchDataExists(any(), any(), any()) } returns false
        coEvery { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) } returns 1L

        backupRepository.importFromBackupStream(csvContent.byteInputStream()).test {
            assertEquals(BackupResult.Success(BackupOperationType.IMPORT), awaitItem())
            awaitComplete()
        }

        coVerify {
            cardRepository.insertNewCard(
                name = "Old card",
                position = null,
                logo = null,
                categoryId = null,
                content = "123",
                color = "#FFFFFF",
                comment = null,
                format = SupportedFormat.EAN_13,
            )
        }
    }

    @Test
    fun `export without cards returns error and writes nothing`() = runTest {
        every { cardRepository.cardsAndCategories } returns flowOf(emptyList())
        val outputStream = ByteArrayOutputStream()

        backupRepository.exportToBackupStream(outputStream).test {
            assertEquals(BackupResult.Error(BackupError.NO_CARDS_TO_EXPORT), awaitItem())
            awaitComplete()
        }

        assertEquals(0, outputStream.size())
    }

    @Test
    fun `export to backup file writes the file of its uri`() = runTest {
        every { cardRepository.cardsAndCategories } returns flowOf(listOf(CardAndCategory(card(), null)))
        val outputStream = ByteArrayOutputStream()
        every { documentStreamOpener.openOutputStream(FILE_URI) } returns outputStream

        backupRepository.exportToBackupFile(FILE_URI).test {
            assertTrue(awaitItem() is BackupResult.Success)
            awaitComplete()
        }

        assertTrue(outputStream.toString().startsWith(BackupRepository.CSV_SCHEME_VERSION.toString()))
    }

    @Test
    fun `import from backup file reads the file of its uri`() = runTest {
        val csvContent = "${BackupRepository.CSV_SCHEME_VERSION}\n"
        every { documentStreamOpener.openInputStream(FILE_URI) } returns csvContent.byteInputStream()

        backupRepository.importFromBackupFile(FILE_URI).test {
            assertEquals(BackupResult.Error(BackupError.NO_CARDS), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `file that can't be opened returns operation failed error`() = runTest {
        every { documentStreamOpener.openInputStream(FILE_URI) } throws FileNotFoundException("Can't read the file")
        every { documentStreamOpener.openOutputStream(FILE_URI) } throws SecurityException("No access")

        backupRepository.importFromBackupFile(FILE_URI).test {
            assertEquals(BackupResult.Error(BackupError.OPERATION_FAILED, "Can't read the file"), awaitItem())
            awaitComplete()
        }
        backupRepository.exportToBackupFile(FILE_URI).test {
            assertEquals(BackupResult.Error(BackupError.OPERATION_FAILED, "No access"), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `hasCardsToExport follows whether there are cards`() = runTest {
        every { cardRepository.cardsAndCategories } returns
                flowOf(emptyList(), listOf(CardAndCategory(card(), null)), listOf(CardAndCategory(card(), null)))

        backupRepository.hasCardsToExport.test {
            assertEquals(false, awaitItem())
            assertEquals(true, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `failed export returns operation failed error with details`() = runTest {
        every { cardRepository.cardsAndCategories } returns flowOf(listOf(CardAndCategory(card(), null)))
        val brokenOutputStream = object : java.io.OutputStream() {
            override fun write(b: Int) = throw java.io.IOException("Disk is full")
        }

        backupRepository.exportToBackupStream(brokenOutputStream).test {
            val result = awaitItem() as BackupResult.Error
            assertEquals(BackupError.OPERATION_FAILED, result.error)
            assertTrue(!result.details.isNullOrBlank())
            awaitComplete()
        }
    }

    private suspend fun assertImportError(csvContent: String, error: BackupError) {
        backupRepository.importFromBackupStream(csvContent.byteInputStream()).test {
            assertEquals(BackupResult.Error(error), awaitItem())
            awaitComplete()
        }
    }

    private fun card() = Card(
        id = 1,
        name = "Card",
        position = 0,
        content = "123",
        color = "#FFFFFF",
        format = SupportedFormat.QR_CODE,
        path = null,
        changedAt = 0,
        isPinned = false,
    )

    @Test
    fun `sync snapshot survives encoding and decoding`() = runTest {
        val snapshot = SyncSnapshot(
            cards = listOf(
                SyncCard(
                    syncId = "id-1",
                    changedAt = 100L,
                    name = "Card, with \"quotes\"",
                    categoryName = "Shops",
                    content = "123",
                    color = "#FFFFFF",
                    format = SupportedFormat.EAN_13,
                    logo = "logo",
                    position = 3,
                    comment = "multi\nline",
                    positionChangedAt = 150L,
                    categoryChangedAt = 170L,
                ),
                SyncCard(
                    syncId = "id-2",
                    changedAt = 200L,
                    name = "Plain",
                    categoryName = null,
                    content = "456",
                    color = "#000000",
                    format = SupportedFormat.QR_CODE,
                    logo = null,
                    position = 0,
                    comment = null,
                ),
            ),
            deletedCards = listOf(DeletedCard(syncId = "id-3", deletedAt = 300L)),
        )

        val decoded = backupRepository.decodeSyncSnapshot(backupRepository.encodeSyncSnapshot(snapshot))

        assertEquals(snapshot, decoded)
    }

    @Test
    fun `backup with columns added after scheme 5 is decoded by apps that do not know them`() = runTest {
        // Apps released with scheme 5 must still read backups that have extra columns at the end
        val content = "5\n" +
                "\"Card\",\"Shops\",\"123\",\"#FFFFFF\",\"QR_CODE\",\"\",\"2\",\"\",\"id-1\",\"100\",\"0\",\"300\",\"400\"\n" +
                "\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"id-2\",\"200\",\"1\",\"\",\"\"\n"

        val snapshot = backupRepository.decodeSyncSnapshot(content)

        assertEquals(listOf("id-1"), snapshot.cards.map { it.syncId })
        assertEquals(100L, snapshot.cards.single().changedAt)
        assertEquals(2, snapshot.cards.single().position)
        assertEquals(listOf(DeletedCard("id-2", 200L)), snapshot.deletedCards)
    }

    @Test
    fun `legacy backup is decoded without sync data`() = runTest {
        val csvContent = "4\n\"Old\",\"Cat\",\"789\",\"#FFFFFF\",\"QR_CODE\",\"\",\"2\",\"\"\n"

        val decoded = backupRepository.decodeSyncSnapshot(csvContent)

        assertEquals(emptyList<DeletedCard>(), decoded.deletedCards)
        val card = decoded.cards.single()
        assertEquals(null, card.syncId)
        assertEquals(0L, card.changedAt)
        assertEquals("Old", card.name)
        assertEquals("Cat", card.categoryName)
        assertEquals(2, card.position)
        assertEquals(null, card.logo)
    }

    @Test(expected = Throwable::class)
    fun `backup of newer scheme version is not decoded`() = runTest {
        backupRepository.decodeSyncSnapshot("${BackupRepository.CSV_SCHEME_VERSION + 1}\n")
    }

    @Test
    fun `import from backup file skips deleted cards`() = runTest {
        val snapshot = SyncSnapshot(
            cards = listOf(
                SyncCard(
                    syncId = "id-1",
                    changedAt = 100L,
                    name = "Alive",
                    categoryName = null,
                    content = "123",
                    color = "#FFFFFF",
                    format = SupportedFormat.QR_CODE,
                    logo = null,
                    position = 0,
                    comment = null,
                ),
            ),
            deletedCards = listOf(DeletedCard(syncId = "id-2", deletedAt = 300L)),
        )
        val inputStream = ByteArrayInputStream(backupRepository.encodeSyncSnapshot(snapshot).toByteArray())
        coEvery { cardRepository.isCardWithSuchDataExists(any(), any(), any()) } returns false
        coEvery { cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any()) } returns 1L

        backupRepository.importFromBackupStream(inputStream).test {
            assertTrue(awaitItem() is BackupResult.Success)
            awaitComplete()
        }

        coVerify(exactly = 1) {
            cardRepository.insertNewCard(any(), any(), any(), any(), any(), any(), any(), any())
        }
        coVerify { cardRepository.insertNewCard(name = "Alive", any(), any(), any(), any(), any(), any(), any()) }
    }
}
