package app.fyle.ai.data.repository

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import app.fyle.ai.data.worker.FileOperationWorker
import app.fyle.ai.domain.model.FileOperation
import app.fyle.ai.domain.model.OperationId
import app.fyle.ai.domain.model.OperationProgress
import app.fyle.ai.domain.model.OperationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkManagerFileOperationRepository(
    private val context: Context
) : FileOperationRepository {

    private val workManager = WorkManager.getInstance(context)

    override fun enqueue(operation: FileOperation): OperationId {
        val inputData = buildInputData(operation)
        val workRequest = OneTimeWorkRequestBuilder<FileOperationWorker>()
            .setInputData(inputData)
            .addTag(operation.id)
            .build()
        
        workManager.enqueue(workRequest)
        return operation.id
    }

    override fun observeOperation(id: OperationId): Flow<OperationProgress?> {
        return workManager.getWorkInfosByTagFlow(id).map { workInfos ->
            workInfos.firstOrNull()?.let { workInfo ->
                val data = workInfo.progress
                val hasProgress = data.getString(FileOperationWorker.KEY_OPERATION_ID) != null
                
                if (!hasProgress) {
                    // Initial state or completed state might not have progress data
                    return@let OperationProgress(
                        operationId = id,
                        processedBytes = 0,
                        totalBytes = 0,
                        processedItems = 0,
                        totalItems = 0,
                        currentItemName = "",
                        status = mapStatus(workInfo.state)
                    )
                }
                
                OperationProgress(
                    operationId = id,
                    processedBytes = data.getLong(FileOperationWorker.KEY_PROCESSED_BYTES, 0),
                    totalBytes = data.getLong(FileOperationWorker.KEY_TOTAL_BYTES, 0),
                    processedItems = data.getInt(FileOperationWorker.KEY_PROCESSED_ITEMS, 0),
                    totalItems = data.getInt(FileOperationWorker.KEY_TOTAL_ITEMS, 0),
                    currentItemName = data.getString(FileOperationWorker.KEY_ITEM_NAME) ?: "",
                    status = OperationStatus.valueOf(data.getString(FileOperationWorker.KEY_STATUS) ?: OperationStatus.RUNNING.name)
                )
            }
        }
    }

    override fun cancelOperation(id: OperationId) {
        workManager.cancelAllWorkByTag(id)
    }

    private fun buildInputData(operation: FileOperation): Data {
        val builder = Data.Builder()
            .putString(FileOperationWorker.KEY_OPERATION_ID, operation.id)
        
        when (operation) {
            is FileOperation.Copy -> {
                builder.putString(FileOperationWorker.KEY_OPERATION_TYPE, FileOperationWorker.TYPE_COPY)
                builder.putStringArray(FileOperationWorker.KEY_SOURCE_URIS, operation.sources.map { it.toString() }.toTypedArray())
                builder.putString(FileOperationWorker.KEY_DESTINATION_URI, operation.destination.toString())
            }
            is FileOperation.Move -> {
                builder.putString(FileOperationWorker.KEY_OPERATION_TYPE, FileOperationWorker.TYPE_MOVE)
                builder.putStringArray(FileOperationWorker.KEY_SOURCE_URIS, operation.sources.map { it.toString() }.toTypedArray())
                builder.putString(FileOperationWorker.KEY_DESTINATION_URI, operation.destination.toString())
            }
            is FileOperation.Delete -> {
                builder.putString(FileOperationWorker.KEY_OPERATION_TYPE, FileOperationWorker.TYPE_DELETE)
                builder.putStringArray(FileOperationWorker.KEY_SOURCE_URIS, operation.sources.map { it.toString() }.toTypedArray())
            }
            is FileOperation.CreateFolder -> {
                // Not yet fully handled in worker, but added for completeness
                builder.putString(FileOperationWorker.KEY_OPERATION_TYPE, "create_folder")
                builder.putString(FileOperationWorker.KEY_DESTINATION_URI, operation.parent.toString())
                builder.putString("folder_name", operation.name)
            }
            is FileOperation.Rename -> {
                builder.putString(FileOperationWorker.KEY_OPERATION_TYPE, "rename")
                builder.putString(FileOperationWorker.KEY_SOURCE_URIS, operation.item.toString())
                builder.putString("new_name", operation.newName)
            }
        }
        return builder.build()
    }

    private fun mapStatus(state: WorkInfo.State): OperationStatus {
        return when (state) {
            WorkInfo.State.ENQUEUED -> OperationStatus.ENQUEUED
            WorkInfo.State.RUNNING -> OperationStatus.RUNNING
            WorkInfo.State.SUCCEEDED -> OperationStatus.SUCCEEDED
            WorkInfo.State.FAILED -> OperationStatus.FAILED
            WorkInfo.State.CANCELLED -> OperationStatus.CANCELLED
            WorkInfo.State.BLOCKED -> OperationStatus.ENQUEUED
        }
    }
}
