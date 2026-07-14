package app.fyle.ai.data.repository

import android.net.Uri
import app.fyle.ai.data.datasource.saf.SafDataSource
import app.fyle.ai.domain.model.FileItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DefaultFileRepository(
    private val safDataSource: SafDataSource
) : FileRepository {

    override fun observeDirectory(dirUri: Uri): Flow<List<FileItem>> = flow {
        emit(safDataSource.listFiles(dirUri))
    }

    override suspend fun listDirectory(dirUri: Uri): List<FileItem> {
        return safDataSource.listFiles(dirUri)
    }
}
