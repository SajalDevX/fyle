# 02 — Development Roadmap

Six phases, each independently shippable and testable.

```mermaid
flowchart LR
    P0["Phase 0<br/>Foundation ✅"] --> P1["Phase 1<br/>Browse"]
    P1 --> P2["Phase 2<br/>Operations"]
    P2 --> P3["Phase 3<br/>Search & Categories"]
    P3 --> P4["Phase 4<br/>Preview & Polish"]
    P4 --> P5["Phase 5<br/>Cloud/Sync (optional)"]
```

## Phase 0 — Foundation ✅ (done)

- [x] Koin DI bootstrapped (`FyleApplication`, `AppModule`)
- [x] MVI skeleton (`MainViewModel`, `MainUiState`, `MainUiEvent`)
- [x] All dependencies added (Room, WorkManager, SAF, Coil, Retrofit, Navigation)
- [x] Manifest permissions declared
- [x] Build verified green

## Phase 1 — Browse (MVP core)

**Goal:** user can pick a storage location and navigate directories.

| # | Task | Notes |
|---|---|---|
| 1.1 | Domain models: `FileItem`, `StorageVolume`, `SortOrder`, `ViewMode` | pure Kotlin |
| 1.2 | `SafDataSource` — wrap `DocumentFile` tree access | `Dispatchers.IO` |
| 1.3 | `StorageRepository` — list volumes, persist tree-URI grants | `takePersistableUriPermission` |
| 1.4 | `FileRepository.listDirectory(uri): Flow<List<FileItem>>` | |
| 1.5 | Navigation graph + `BrowserScreen` (list/grid, breadcrumbs) | navigation-compose |
| 1.6 | `HomeScreen` — storage volumes, quick categories | |
| 1.7 | Sorting (name/date/size/type) via use case on `Dispatchers.Default` | |

**Acceptance:** open app → grant folder via SAF picker → browse subdirectories,
rotate device without losing state, sort entries.

## Phase 2 — File Operations

**Goal:** copy, move, rename, delete, create-folder with progress and undo.

| # | Task | Notes |
|---|---|---|
| 2.1 | `FileOperation` domain model + operation queue | |
| 2.2 | `FileOperationWorker` (CoroutineWorker) with progress via `setProgress` | survives process death |
| 2.3 | Foreground notification with cancel action | `setForeground` |
| 2.4 | Selection mode UI (multi-select, contextual top bar) | |
| 2.5 | Conflict resolution dialog (skip / replace / keep both) | |
| 2.6 | Trash: Room-backed soft delete with restore, auto-purge after 30 days | |
| 2.7 | Room entities: `OperationHistoryEntity`, `TrashEntity` | KSP verifies here |

**Acceptance:** copy a 1 GB folder, kill the app mid-copy → operation completes;
delete → snackbar undo restores files.

## Phase 3 — Search & Categories

| # | Task | Notes |
|---|---|---|
| 3.1 | `MediaStoreDataSource` — query Images/Video/Audio/Documents/Downloads | fast, indexed |
| 3.2 | Category screens (all images, large files, recent) | |
| 3.3 | Recursive SAF search with `Flow` streaming results + debounce | cancellable |
| 3.4 | Recents & bookmarks (Room: `BookmarkEntity`, `RecentEntity`) | |
| 3.5 | Storage analyzer — largest files/folders, usage chart | `Dispatchers.Default` |

**Acceptance:** search returns streamed results while typing; categories load
via MediaStore in <500 ms on mid-range device.

## Phase 4 — Preview & Polish

| # | Task | Notes |
|---|---|---|
| 4.1 | Image viewer (Coil), text viewer, open-with intent fallback | |
| 4.2 | Thumbnails in browser (Coil + video frame decoding) | |
| 4.3 | Selected Photos Access (Android 14+) handling | see 06-permissions |
| 4.4 | ZIP compress/extract (`java.util.zip`, WorkManager) | |
| 4.5 | Share sheet integration (`FileProvider`) | |
| 4.6 | Dark theme audit, animations, empty/error states | |

## Phase 5 — Cloud / Sync (optional, uses Retrofit)

| # | Task | Notes |
|---|---|---|
| 5.1 | Define backend API contract (kotlinx-serialization DTOs) | |
| 5.2 | Upload/download workers with WorkManager constraints (Wi-Fi only, charging) | |
| 5.3 | Sync conflict strategy | |

## Definition of Done (every task)

1. Code follows the MVI/package conventions in [01-architecture.md](01-architecture.md).
2. Repository/use case logic has unit tests (see [07-testing.md](07-testing.md)).
3. No blocking I/O on the main thread (verified with StrictMode in debug builds).
4. `./gradlew :app:assembleDebug` and `:app:testDebugUnitTest` pass.
