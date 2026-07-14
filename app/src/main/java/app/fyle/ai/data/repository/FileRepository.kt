package app.fyle.ai.data.repository

import android.net.Uri
import app.fyle.ai.domain.model.FileItem
import kotlinx.coroutines.flow.Flow

interface FileRepository {
    fun observeDirectory(dirUri: Uri): Flow<List<FileItem>>
    suspend fun listDirectory(dirUri: Uri): List<FileItem>
}
