package my.cardholder.util

import android.content.Context
import androidx.core.net.toUri
import java.io.FileNotFoundException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/** Opens files chosen by the user, such as backups, by their content uris */
class DocumentStreamOpener @Inject constructor(
    private val context: Context,
) {

    fun openInputStream(fileUri: String): InputStream {
        return context.contentResolver.openInputStream(fileUri.toUri())
            ?: throw FileNotFoundException("Can't read the file")
    }

    fun openOutputStream(fileUri: String): OutputStream {
        return context.contentResolver.openOutputStream(fileUri.toUri())
            ?: throw FileNotFoundException("Can't write the file")
    }
}
