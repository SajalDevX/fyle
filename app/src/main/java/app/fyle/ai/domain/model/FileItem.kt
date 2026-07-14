package app.fyle.ai.domain.model

import android.net.Uri

data class FileItem(
    val id: String,
    val uri: Uri,
    val name: String,
    val mimeType: String?,
    val sizeBytes: Long,
    val lastModified: Long,
    val isDirectory: Boolean,
    val source: FileSource
)

enum class FileSource {
    SAF,
    MEDIA_STORE,
    LOCAL
}
