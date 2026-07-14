# 04 — UI Screens, Navigation & Flows

## Screen Map

```mermaid
flowchart TD
    HOME["HomeScreen<br/>volumes + categories + recents"]
    BROWSER["BrowserScreen<br/>directory listing"]
    SEARCH["SearchScreen"]
    CATEGORY["CategoryScreen<br/>images/video/audio/docs/large"]
    VIEWER["ViewerScreen<br/>image/text preview"]
    TRASH["TrashScreen"]
    SETTINGS["SettingsScreen"]

    HOME -->|"tap volume"| BROWSER
    HOME -->|"tap category"| CATEGORY
    HOME --> SEARCH
    HOME --> TRASH
    HOME --> SETTINGS
    BROWSER -->|"tap dir"| BROWSER
    BROWSER -->|"tap file"| VIEWER
    CATEGORY -->|"tap file"| VIEWER
    SEARCH -->|"tap result"| BROWSER
```

## Navigation Routes (navigation-compose)

```kotlin
sealed interface Route {
    @Serializable data object Home : Route
    @Serializable data class Browser(val treeUri: String, val dirUri: String? = null) : Route
    @Serializable data class Category(val type: CategoryType) : Route
    @Serializable data object Search : Route
    @Serializable data class Viewer(val uri: String, val mimeType: String?) : Route
    @Serializable data object Trash : Route
    @Serializable data object Settings : Route
}
```

Type-safe navigation (navigation-compose 2.8+ supports `@Serializable` routes —
kotlinx-serialization is already applied).

## Key User Flows

### Flow 1 — First launch / grant storage

```mermaid
sequenceDiagram
    actor U as User
    participant H as HomeScreen
    participant VM as HomeViewModel
    participant SR as StorageRepository
    participant SAF as System SAF Picker

    U->>H: taps "Add storage"
    H->>SAF: ACTION_OPEN_DOCUMENT_TREE
    SAF-->>H: treeUri result
    H->>VM: onEvent(GrantReceived(treeUri))
    VM->>SR: persistGrant(treeUri)
    SR->>SR: takePersistableUriPermission + Room insert
    SR-->>VM: volumes Flow emits
    VM-->>H: uiState.volumes updated
```

### Flow 2 — Browse & open a file

```mermaid
sequenceDiagram
    actor U as User
    participant B as BrowserScreen
    participant VM as BrowserViewModel
    participant FR as FileRepository

    U->>B: taps folder row
    B->>VM: onEvent(Open(item))
    alt item is directory
        VM->>FR: observeDirectory(item.uri)
        FR-->>VM: Flow<List<FileItem>>
        VM-->>B: uiState { entries, currentDir }
    else item is file
        VM-->>B: effect NavigateToViewer(item)
        B->>B: navController.navigate(Route.Viewer(...))
    end
```

### Flow 3 — Multi-select copy with progress

```mermaid
sequenceDiagram
    actor U as User
    participant B as BrowserScreen
    participant VM as BrowserViewModel
    participant OR as FileOperationRepository
    participant W as FileOperationWorker

    U->>B: long-press → selection mode
    U->>B: taps Copy, picks destination
    B->>VM: onEvent(CopyTo(dest))
    VM->>OR: enqueue(Copy(selection, dest))
    OR->>W: WorkManager.enqueueUniqueWork
    W-->>OR: setProgress(bytes, total)
    OR-->>VM: observeProgress(id) Flow
    VM-->>B: uiState.activeOperation (progress bar)
    W-->>OR: Success
    VM-->>B: effect ShowSnackbar("Copied 12 items")
```

## State Collection Pattern (every screen)

```kotlin
@Composable
fun BrowserScreen(
    onNavigate: (Route) -> Unit,
    viewModel: BrowserViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEffects.collect { effect ->
            when (effect) {
                is BrowserUiEffect.NavigateToViewer -> onNavigate(Route.Viewer(...))
                is BrowserUiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(...)
            }
        }
    }
    // render from `state` only
}
```

## Shared Components (`ui/components/`)

| Component | Used by |
|---|---|
| `FileRow` / `FileGridCell` | Browser, Category, Search, Trash |
| `BreadcrumbBar` | Browser |
| `SelectionTopBar` | Browser, Category, Trash |
| `SortMenu` | Browser, Category |
| `OperationProgressBar` | Browser (bottom-docked) |
| `EmptyState` / `ErrorState` | all screens |
| `ConfirmDialog` | delete, conflict resolution |

## UX Requirements

- Back press: exits selection mode first, then navigates up directory, then pops.
- Selection state lives in `UiState` (survives rotation).
- All lists use `LazyColumn`/`LazyVerticalGrid` with stable `key = item.id`.
- Loading: skeleton shimmer for first load, pull-to-refresh thereafter.
- Errors are inline states with a Retry action — never dead-ends.
