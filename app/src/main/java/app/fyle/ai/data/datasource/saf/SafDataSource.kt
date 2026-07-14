package app.fyle.ai.data.datasource.saf

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import app.fyle.ai.domain.model.FileItem
import app.fyle.ai.domain.model.FileSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class SafDataSource(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun listFiles(dirUri: Uri): List<FileItem> = withContext(ioDispatcher) {
        val rootDoc = DocumentFile.fromTreeUri(context, dirUri)
        rootDoc?.listFiles()?.map { it.toFileItem() } ?: emptyList()
    }

    private fun DocumentFile.toFileItem(): FileItem {
        return FileItem(
            id = uri.toString(),
            uri = uri,
            name = name ?: "Unknown",
            mimeType = type,
            sizeBytes = length(),
            lastModified = lastModified(),
            isDirectory = isDirectory,
            source = FileSource.SAF
        )
    }
}
