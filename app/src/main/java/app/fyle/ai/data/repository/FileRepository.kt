package app.fyle.ai.data.repository

import android.net.Uri
import app.fyle.ai.domain.model.FileItem
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun observeDirectory(path: String): Flow<List<FileItem>>
    suspend fun listDirectory(path: String): List<FileItem>
    
    // Compatibility for SAF (still useful for specific picked trees)
    suspend fun listDirectorySaf(dirUri: Uri): List<FileItem>
}
