package app.fyle.ai.data.repository

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import app.fyle.ai.data.db.dao.StorageGrantDao
import app.fyle.ai.data.db.entities.StorageGrantEntity
import app.fyle.ai.domain.model.StorageVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultStorageRepository(
    private val context: Context,
    private val storageGrantDao: StorageGrantDao
) : StorageRepository {

    override fun observeVolumes(): Flow<List<StorageVolume>> {
        return storageGrantDao.getAllGrants().map { grants ->
            val volumes = mutableListOf<StorageVolume>()
            
            // Add internal storage
            volumes.add(getInternalStorageVolume())
            
            // Add persisted SAF grants
            grants.forEach { grant ->
                volumes.add(
                    StorageVolume(
                        id = grant.treeUri,
                        name = grant.displayName,
                        totalSpace = 0, // We can't easily get space for SAF tree without more work
                        availableSpace = 0,
                        rootUri = Uri.parse(grant.treeUri),
                        isInternal = false
                    )
                )
            }
            volumes
        }
    }

    override suspend fun persistGrant(treeUri: Uri, displayName: String) {
        storageGrantDao.insertGrant(
            StorageGrantEntity(
                treeUri = treeUri.toString(),
                displayName = displayName
            )
        )
    }

    override suspend fun releaseGrant(treeUri: Uri) {
        storageGrantDao.deleteGrantByUri(treeUri.toString())
    }

    private fun getInternalStorageVolume(): StorageVolume {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        return StorageVolume(
            id = "internal",
            name = "Internal Storage",
            totalSpace = stat.blockCountLong * stat.blockSizeLong,
            availableSpace = stat.availableBlocksLong * stat.blockSizeLong,
            rootUri = null, // Internal is special
            isInternal = true
        )
    }
}
