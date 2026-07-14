package app.fyle.ai.domain.model

import android.net.Uri
import java.util.UUID

typealias OperationId = String

sealed interface FileOperation {
    val id: OperationId
    val sources: List<Uri>

    data class Copy(
        override val id: OperationId = UUID.randomUUID().toString(),
        override val sources: List<Uri>,
        val destination: Uri
    ) : FileOperation

    data class Move(
        override val id: OperationId = UUID.randomUUID().toString(),
        override val sources: List<Uri>,
        val destination: Uri
    ) : FileOperation

    data class Delete(
        override val id: OperationId = UUID.randomUUID().toString(),
        override val sources: List<Uri>,
        val permanent: Boolean = false
    ) : FileOperation

    data class CreateFolder(
        override val id: OperationId = UUID.randomUUID().toString(),
        val parent: Uri,
        val name: String
    ) : FileOperation {
        override val sources: List<Uri> = emptyList()
    }

    data class Rename(
        override val id: OperationId = UUID.randomUUID().toString(),
        val item: Uri,
        val newName: String
    ) : FileOperation {
        override val sources: List<Uri> = listOf(item)
    }
}

data class OperationProgress(
    val operationId: OperationId,
    val processedBytes: Long,
    val totalBytes: Long,
    val processedItems: Int,
    val totalItems: Int,
    val currentItemName: String,
    val status: OperationStatus
) {
    val percentage: Float get() = if (totalBytes > 0) processedBytes.toFloat() / totalBytes else 0f
}

enum class OperationStatus {
    ENQUEUED,
    RUNNING,
    SUCCEEDED,
    FAILED,
    CANCELLED
}
