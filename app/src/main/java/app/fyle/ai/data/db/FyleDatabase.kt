package app.fyle.ai.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import app.fyle.ai.data.db.dao.StorageGrantDao
import app.fyle.ai.data.db.entities.StorageGrantEntity

@Database(
    entities = [StorageGrantEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FyleDatabase : RoomDatabase() {
    abstract fun storageGrantDao(): StorageGrantDao
}
