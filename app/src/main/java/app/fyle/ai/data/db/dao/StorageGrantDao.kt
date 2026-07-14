package app.fyle.ai.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.fyle.ai.data.db.entities.StorageGrantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StorageGrantDao {
    @Query("SELECT * FROM storage_grants")
    fun getAllGrants(): Flow<List<StorageGrantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrant(grant: StorageGrantEntity)

    @Delete
    suspend fun deleteGrant(grant: StorageGrantEntity)
    
    @Query("DELETE FROM storage_grants WHERE treeUri = :uri")
    suspend fun deleteGrantByUri(uri: String)
}
