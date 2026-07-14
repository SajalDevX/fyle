package app.fyle.ai.data.repository

import app.fyle.ai.domain.model.FileOperation
import app.fyle.ai.domain.model.OperationId
import app.fyle.ai.domain.model.OperationProgress
import kotlinx.coroutines.flow.Flow

interface FileOperationRepository {
    fun enqueue(operation: FileOperation): OperationId
    fun observeOperation(id: OperationId): Flow<OperationProgress?>
    fun cancelOperation(id: OperationId)
}
