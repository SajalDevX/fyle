# 03 — Data Layer

## Storage Access Strategy

Android storage is fragmented; Fyle uses **three complementary datasources**
behind a single `FileRepository` interface:

```mermaid
flowchart TD
    REPO["FileRepository"] --> SAF["SafDataSource<br/>(DocumentFile)"]
    REPO --> MS["MediaStoreDataSource<br/>(ContentResolver)"]
    REPO --> LOCAL["LocalFileDataSource<br/>(java.io.File)"]

    SAF -->|"User-picked trees<br/>full CRUD"| EXT["Any folder incl. SD card"]
    MS -->|"Read + limited write<br/>indexed & fast"| SHARED["Shared media:<br/>Images/Video/Audio/Downloads"]
    LOCAL -->|"Full unrestricted access"| PRIV["App-private dirs:<br/>filesDir, cacheDir, getExternalFilesDir"]
```

| Datasource | Access scope | Speed | Write? | Permission needed |
|---|---|---|---|---|
| SAF (`DocumentFile`) | Any tree the user grants | Slow (IPC per call) | ✅ Full | None (user picker) |
| MediaStore | Shared media collections | Fast (indexed) | Own files only* | `READ_MEDIA_*` |
| `java.io.File` | App-private dirs | Fastest | ✅ Full | None |

*Writing/deleting other apps' media requires `createWriteRequest` /
`createDeleteRequest` recoverable intents (Android 11+).

### SAF key points

- Persist grants: `contentResolver.takePersistableUriPermission(uri, FLAG_GRANT_READ|WRITE)`.
- Store granted tree URIs in Room so volumes reappear on next launch.
- `DocumentFile.listFiles()` is slow → prefer `DocumentsContract` cursor queries
  for large dirs (single query vs N IPC round-trips):

```kotlin
val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
contentResolver.query(childrenUri, PROJECTION, null, null, null)
```

## Domain Model

```kotlin
data class FileItem(
    val id: FileId,            // stable key: uri string
    val uri: Uri,
    val name: String,
    val mimeType: String?,
    val sizeBytes: Long,
    val lastModified: Long,
    val isDirectory: Boolean,
    val source: Source,        // SAF | MEDIA_STORE | LOCAL
)

enum class SortOrder { NAME_ASC, NAME_DESC, DATE_ASC, DATE_DESC, SIZE_ASC, SIZE_DESC, TYPE }
```

## Room Schema

Room stores **metadata only** — never file contents.

```mermaid
erDiagram
    STORAGE_GRANT {
        string treeUri PK
        string displayName
        long grantedAt
    }
    BOOKMARK {
        long id PK
        string uri
        string displayName
        long createdAt
    }
    RECENT {
        long id PK
        string uri
        string displayName
        string mimeType
        long accessedAt
    }
    TRASH {
        long id PK
        string originalUri
        string trashedPath
        string displayName
        long sizeBytes
        long deletedAt
    }
    OPERATION_HISTORY {
        long id PK
        string type
        string sourceUris
        string destUri
        string status
        long startedAt
        long finishedAt
    }
```

```kotlin
@Database(
    entities = [
        StorageGrantEntity::class, BookmarkEntity::class, RecentEntity::class,
        TrashEntity::class, OperationHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FyleDatabase : RoomDatabase() { /* DAOs */ }
```

- DAOs return `Flow<List<T>>` for reactive UI, `suspend` for writes.
- Enable `exportSchema` + schema directory for migration tests.

## Repository Contracts

```kotlin
interface StorageRepository {
    fun observeVolumes(): Flow<List<StorageVolume>>
    suspend fun persistGrant(treeUri: Uri)
    suspend fun releaseGrant(treeUri: Uri)
}

interface FileRepository {
    fun observeDirectory(dir: Uri): Flow<List<FileItem>>
    suspend fun createDirectory(parent: Uri, name: String): Result<FileItem>
    suspend fun rename(item: FileItem, newName: String): Result<FileItem>
    fun search(root: Uri, query: String): Flow<FileItem>        // streaming
}

interface FileOperationRepository {
    suspend fun enqueue(op: FileOperation): OperationId          // → WorkManager
    fun observeProgress(id: OperationId): Flow<OperationProgress>
    suspend fun cancel(id: OperationId)
}

interface TrashRepository {
    fun observeTrash(): Flow<List<TrashItem>>
    suspend fun moveToTrash(items: List<FileItem>): Result<Unit>
    suspend fun restore(items: List<TrashItem>): Result<Unit>
    suspend fun purge(olderThan: Duration)
}
```

## Koin Wiring (DataModule)

```kotlin
val dataModule = module {
    single(named("io")) { Dispatchers.IO as CoroutineDispatcher }
    single(named("default")) { Dispatchers.Default as CoroutineDispatcher }

    single {
        Room.databaseBuilder(androidContext(), FyleDatabase::class.java, "fyle.db").build()
    }
    single { get<FyleDatabase>().bookmarkDao() }
    // ... other DAOs

    single { SafDataSource(androidContext(), get(named("io"))) }
    single { MediaStoreDataSource(androidContext(), get(named("io"))) }

    single<StorageRepository> { DefaultStorageRepository(get(), get()) }
    single<FileRepository> { DefaultFileRepository(get(), get(), get(named("io"))) }
    single<FileOperationRepository> { WorkManagerOperationRepository(androidContext()) }
    single<TrashRepository> { DefaultTrashRepository(get(), get()) }
}
```

## Caching & Performance

- **Directory listings:** in-memory LRU keyed by tree URI; invalidate on any write op.
- **Thumbnails:** Coil handles disk/memory cache; use `videoFrameMillis` for videos.
- **Large dirs:** paginate rendering with `LazyColumn` keys = `FileItem.id`.
- **MediaStore over SAF** for category views — it is indexed and 10-100x faster.
