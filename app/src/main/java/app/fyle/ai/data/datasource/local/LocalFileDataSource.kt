package app.fyle.ai.data.datasource.local

import android.net.Uri
import app.fyle.ai.domain.model.FileItem
import app.fyle.ai.domain.model.FileSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import androidx.core.net.toUri

class LocalFileDataSource(
    private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun listFiles(path: String): List<FileItem> = withContext(ioDispatcher) {
        val root = File(path)
        if (!root.exists() || !root.isDirectory) return@withContext emptyList()

        root.listFiles()?.map { it.toFileItem() } ?: emptyList()
    }

    private fun File.toFileItem(): FileItem {
        return FileItem(
            id = absolutePath,
            uri = toUri(),
            name = name,
            mimeType = if (isDirectory) null else getMimeType(extension),
            sizeBytes = if (isDirectory) 0 else length(),
            lastModified = lastModified(),
            isDirectory = isDirectory,
            source = FileSource.LOCAL
        )
    }

    private fun getMimeType(extension: String): String {
        return android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase()) 
            ?: "application/octet-stream"
    }
}
