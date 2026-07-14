# 05 — File Operations Engine

Long-running operations (copy/move/delete/compress) must survive app death and
report progress → they run in **WorkManager** `CoroutineWorker`s.

## Operation Model

```kotlin
sealed interface FileOperation {
    val id: OperationId
    val sources: List<Uri>

    data class Copy(override val id: OperationId, override val sources: List<Uri>, val dest: Uri) : FileOperation
    data class Move(override val id: OperationId, override val sources: List<Uri>, val dest: Uri) : FileOperation
    data class Delete(override val id: OperationId, override val sources: List<Uri>, val toTrash: Boolean) : FileOperation
    data class Compress(override val id: OperationId, override val sources: List<Uri>, val dest: Uri) : FileOperation
    data class Extract(override val id: OperationId, override val sources: List<Uri>, val dest: Uri) : FileOperation
}

data class OperationProgress(
    val processedBytes: Long,
    val totalBytes: Long,
    val processedItems: Int,
    val totalItems: Int,
    val currentItemName: String,
    val state: State,          // ENQUEUED, RUNNING, SUCCEEDED, FAILED, CANCELLED
)
```

## Execution Pipeline

```mermaid
flowchart LR
    VM["ViewModel"] -->|"enqueue(op)"| REPO["FileOperationRepository"]
    REPO -->|"serialize op → inputData"| WM["WorkManager"]
    WM --> W["FileOperationWorker"]
    W -->|"setProgress()"| WM
    WM -->|"getWorkInfoByIdFlow"| REPO
    REPO -->|"Flow&lt;OperationProgress&gt;"| VM
    W -->|"setForeground()"| N["Notification<br/>progress + cancel"]
    W -->|"write result"| DB["Room OperationHistory"]
```

### Worker rules

1. **Pre-flight scan** — walk sources to compute `totalBytes`/`totalItems`
   before copying (enables accurate progress).
2. **Two-phase move** — same volume: try `DocumentsContract.moveDocument`
   (instant); cross-volume: copy + verify + delete source.
3. **Chunked streams** — 8 KB buffer `input.copyTo(output)`, check
   `isStopped` between items for cancellation.
4. **Conflict policy passed as input** — `SKIP | REPLACE | KEEP_BOTH` decided
   in UI before enqueue (pre-scan detects collisions).
5. **Foreground service type** — `dataSync`, with cancel action pending intent.
6. **Unique work** — `enqueueUniqueWork(opId, ExistingWorkPolicy.KEEP, request)`.

## Delete & Trash

```mermaid
flowchart TD
    DEL["Delete requested"] --> Q{toTrash?}
    Q -->|yes| MV["Move to app-private<br/>trash dir + Room TrashEntity"]
    Q -->|no / purge| RM["Permanent delete"]
    MV --> SNACK["Snackbar with UNDO (5s)"]
    SNACK -->|undo| RESTORE["Restore to originalUri"]
    PURGE["Daily WorkManager<br/>periodic job"] -->|"> 30 days"| RM
```

- Trash lives in `context.filesDir/trash/` (no permission needed, always writable).
- SAF sources are *moved* into trash (copy+delete for cross-volume).
- A `PeriodicWorkRequest` (daily, requires charging) purges expired items.

## Cancellation & Failure Semantics

| Scenario | Behaviour |
|---|---|
| User cancels | Worker stops at item boundary; already-copied items kept; history = CANCELLED |
| Storage full | Fail fast with `StorageFullException` → UiState error with required vs free bytes |
| Source vanished mid-op | Skip item, record in per-item failure list, continue |
| Process death | WorkManager re-runs worker; worker is idempotent (skips already-copied identical files) |

## ZIP Compress / Extract (Phase 4)

- `java.util.zip.ZipOutputStream` / `ZipInputStream` over SAF streams.
- **Zip-slip protection**: reject entries whose canonical path escapes dest dir.
- Entry-level progress (`processedItems / totalItems`).
