package app.fyle.ai.domain.model

import android.net.Uri

data class StorageVolume(
    val id: String,
    val name: String,
    val totalSpace: Long,
    val availableSpace: Long,
    val rootUri: Uri? = null,
    val isInternal: Boolean = false
) {
    val usedSpace: Long get() = totalSpace - availableSpace
    val usedPercentage: Float get() = if (totalSpace > 0) usedSpace.toFloat() / totalSpace else 0f
}
