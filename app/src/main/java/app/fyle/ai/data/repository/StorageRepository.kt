package app.fyle.ai.data.repository

import android.net.Uri
import app.fyle.ai.domain.model.StorageVolume
import kotlinx.coroutines.flow.Flow

interface StorageRepository {
    fun observeVolumes(): Flow<List<StorageVolume>>
    suspend fun persistGrant(treeUri: Uri, displayName: String)
    suspend fun releaseGrant(treeUri: Uri)
}
