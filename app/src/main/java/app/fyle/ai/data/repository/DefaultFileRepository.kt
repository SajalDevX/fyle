package app.fyle.ai.data.repository

import android.net.Uri
import app.fyle.ai.data.datasource.saf.SafDataSource
import app.fyle.ai.data.datasource.local.LocalFileDataSource
import app.fyle.ai.domain.model.FileItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DefaultFileRepository(
    private val localDataSource: LocalFileDataSource,
    private val safDataSource: SafDataSource
) : FileRepository {

    override fun observeDirectory(path: String): Flow<List<FileItem>> = flow {
        emit(localDataSource.listFiles(path))
    }

    override suspend fun listDirectory(path: String): List<FileItem> {
        return localDataSource.listFiles(path)
    }

    override suspend fun listDirectorySaf(dirUri: Uri): List<FileItem> {
        return safDataSource.listFiles(dirUri)
    }
}
