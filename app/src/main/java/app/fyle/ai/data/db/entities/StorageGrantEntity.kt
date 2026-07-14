package app.fyle.ai.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "storage_grants")
data class StorageGrantEntity(
    @PrimaryKey val treeUri: String,
    val displayName: String,
    val grantedAt: Long = System.currentTimeMillis()
)
