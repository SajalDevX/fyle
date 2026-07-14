package app.fyle.ai.data.worker

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import app.fyle.ai.domain.model.OperationProgress
import app.fyle.ai.domain.model.OperationStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FileOperationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val operationId = inputData.getString(KEY_OPERATION_ID) ?: return@withContext Result.failure()
        val type = inputData.getString(KEY_OPERATION_TYPE) ?: return@withContext Result.failure()
        val sourceUris = inputData.getStringArray(KEY_SOURCE_URIS)?.map { Uri.parse(it) } ?: emptyList()
        val destinationUri = inputData.getString(KEY_DESTINATION_URI)?.let { Uri.parse(it) }

        updateProgress(operationId, 0, 0, 0, sourceUris.size, "Starting...", OperationStatus.RUNNING)

        try {
            when (type) {
                TYPE_COPY -> handleCopy(operationId, sourceUris, destinationUri!!)
                TYPE_MOVE -> handleMove(operationId, sourceUris, destinationUri!!)
                TYPE_DELETE -> handleDelete(operationId, sourceUris)
                else -> return@withContext Result.failure()
            }
            Result.success()
        } catch (e: Exception) {
            updateProgress(operationId, 0, 0, 0, sourceUris.size, e.message ?: "Failed", OperationStatus.FAILED)
            Result.failure()
        }
    }

    private suspend fun handleCopy(operationId: String, sources: List<Uri>, dest: Uri) {
        val destDir = DocumentFile.fromTreeUri(applicationContext, dest) ?: throw Exception("Invalid destination")
        
        sources.forEachIndexed { index, source ->
            val sourceFile = DocumentFile.fromSingleUri(applicationContext, source) ?: return@forEachIndexed
            updateProgress(operationId, 0, 0, index + 1, sources.size, sourceFile.name ?: "", OperationStatus.RUNNING)
            
            // Simplified copy logic
            sourceFile.name?.let { name ->
                val newFile = destDir.createFile(sourceFile.type ?: "application/octet-stream", name)
                if (newFile != null) {
                    applicationContext.contentResolver.openInputStream(source)?.use { input ->
                        applicationContext.contentResolver.openOutputStream(newFile.uri)?.use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
        }
        updateProgress(operationId, 100, 100, sources.size, sources.size, "Completed", OperationStatus.SUCCEEDED)
    }

    private suspend fun handleMove(operationId: String, sources: List<Uri>, dest: Uri) {
        handleCopy(operationId, sources, dest)
        handleDelete(operationId, sources)
    }

    private suspend fun handleDelete(operationId: String, sources: List<Uri>) {
        sources.forEachIndexed { index, source ->
            val sourceFile = DocumentFile.fromSingleUri(applicationContext, source) ?: return@forEachIndexed
            updateProgress(operationId, 0, 0, index + 1, sources.size, sourceFile.name ?: "", OperationStatus.RUNNING)
            sourceFile.delete()
        }
        updateProgress(operationId, 100, 100, sources.size, sources.size, "Deleted", OperationStatus.SUCCEEDED)
    }

    private suspend fun updateProgress(
        id: String,
        processedBytes: Long,
        totalBytes: Long,
        processedItems: Int,
        totalItems: Int,
        name: String,
        status: OperationStatus
    ) {
        setProgress(
            workDataOf(
                KEY_OPERATION_ID to id,
                KEY_PROCESSED_BYTES to processedBytes,
                KEY_TOTAL_BYTES to totalBytes,
                KEY_PROCESSED_ITEMS to processedItems,
                KEY_TOTAL_ITEMS to totalItems,
                KEY_ITEM_NAME to name,
                KEY_STATUS to status.name
            )
        )
    }

    companion object {
        const val KEY_OPERATION_ID = "op_id"
        const val KEY_OPERATION_TYPE = "op_type"
        const val KEY_SOURCE_URIS = "source_uris"
        const val KEY_DESTINATION_URI = "dest_uri"
        
        const val KEY_PROCESSED_BYTES = "processed_bytes"
        const val KEY_TOTAL_BYTES = "total_bytes"
        const val KEY_PROCESSED_ITEMS = "processed_items"
        const val KEY_TOTAL_ITEMS = "total_items"
        const val KEY_ITEM_NAME = "item_name"
        const val KEY_STATUS = "status"

        const val TYPE_COPY = "copy"
        const val TYPE_MOVE = "move"
        const val TYPE_DELETE = "delete"
    }
}
