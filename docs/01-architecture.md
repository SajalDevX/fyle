# 01 — Architecture

## Overview

Fyle uses a **3-layer architecture** with **MVI (Model–View–Intent)** in the
presentation layer. This extends the pattern already present in
`MainViewModel` / `MainUiState` / `MainUiEvent`.

```mermaid
flowchart TB
    subgraph UI["UI Layer (Compose)"]
        SCREEN["Screens / Composables"]
        VM["ViewModels<br/>StateFlow&lt;UiState&gt; + SharedFlow&lt;UiEffect&gt;"]
    end
    subgraph DOMAIN["Domain Layer (optional, pure Kotlin)"]
        UC["UseCases<br/>e.g. CopyFilesUseCase, SearchFilesUseCase"]
        MODEL["Domain Models<br/>FileItem, StorageVolume, FileOperation"]
    end
    subgraph DATA["Data Layer"]
        REPO["Repositories (interfaces + impls)"]
        SAF["SAF DataSource<br/>DocumentFile"]
        MEDIA["MediaStore DataSource"]
        ROOM["Room DB<br/>bookmarks, recents, op-history"]
        FS["java.io File DataSource<br/>app-private dirs"]
    end

    SCREEN -- "dispatch(UiEvent)" --> VM
    VM -- "collectAsStateWithLifecycle" --> SCREEN
    VM --> UC
    UC --> REPO
    REPO --> SAF
    REPO --> MEDIA
    REPO --> ROOM
    REPO --> FS
```

## MVI Contract (per screen)

Each screen defines three types, following the existing `ui/state` pattern:

```kotlin
// 1. Immutable state — everything the screen needs to render
data class BrowserUiState(
    val currentDir: FileItem? = null,
    val entries: List<FileItem> = emptyList(),
    val selection: Set<FileId> = emptySet(),
    val sortOrder: SortOrder = SortOrder.NAME_ASC,
    val viewMode: ViewMode = ViewMode.LIST,
    val isLoading: Boolean = false,
    val error: UiText? = null,
)

// 2. User intents — everything the user can do
sealed interface BrowserUiEvent {
    data class Open(val item: FileItem) : BrowserUiEvent
    data class ToggleSelect(val item: FileItem) : BrowserUiEvent
    data class Sort(val order: SortOrder) : BrowserUiEvent
    data object NavigateUp : BrowserUiEvent
    data object Refresh : BrowserUiEvent
}

// 3. One-shot effects — toast, navigation, dialogs (SharedFlow)
sealed interface BrowserUiEffect {
    data class ShowSnackbar(val text: UiText) : BrowserUiEffect
    data class NavigateToViewer(val item: FileItem) : BrowserUiEffect
    data object ShowDeleteConfirm : BrowserUiEffect
}
```

**Rules:**
- `StateFlow` for state → survives rotation, always replayable.
- `SharedFlow(extraBufferCapacity = 8)` for effects → never re-delivered.
- One `onEvent(event)` entry point per ViewModel (already the convention).

## Target Package Structure

```
app.fyle.ai/
├── FyleApplication.kt
├── MainActivity.kt
├── di/
│   ├── AppModule.kt          # existing — aggregates all modules
│   ├── DataModule.kt         # repositories, datasources, Room, dispatchers
│   ├── DomainModule.kt       # use cases
│   └── ViewModelModule.kt    # viewmodel factories
├── domain/
│   ├── model/                # FileItem, StorageVolume, FileOperation, SortOrder
│   └── usecase/              # one class per operation
├── data/
│   ├── repository/           # interfaces + Default* impls (existing pattern)
│   ├── datasource/
│   │   ├── saf/              # DocumentFile wrapper
│   │   ├── mediastore/       # MediaStore queries
│   │   └── local/            # java.io for app-private storage
│   ├── db/                   # Room: FyleDatabase, DAOs, entities
│   └── worker/               # WorkManager CoroutineWorkers
└── ui/
    ├── navigation/           # NavHost, routes, deep links
    ├── theme/                # existing
    ├── state/                # existing shared state types
    ├── components/           # shared composables (FileRow, Breadcrumb, ...)
    ├── home/                 # dashboard screen
    ├── browser/              # directory browser screen
    ├── search/               # search screen
    ├── viewer/               # file preview screen
    └── settings/             # settings screen
```

## Dependency Injection (Koin)

```mermaid
flowchart LR
    APP["appModule"] --> DATA["dataModule"]
    APP --> DOMAIN["domainModule"]
    APP --> VM["viewModelModule"]
    DATA --> D1["Dispatchers (named io/default)"]
    DATA --> D2["FyleDatabase + DAOs (single)"]
    DATA --> D3["FileRepository (single)"]
    DOMAIN --> U1["UseCases (factory)"]
    VM --> V1["ViewModels (factory)"]
```

Conventions:
- `single` for DB, repositories, dispatchers.
- `factory` for use cases and ViewModels (existing convention in `AppModule`).
- Dispatchers injected via `named("io")` / `named("default")` qualifiers so
  tests can substitute test dispatchers.

## Threading Model

| Work | Where | Mechanism |
|---|---|---|
| Directory listing, file I/O | `Dispatchers.IO` | `withContext` in datasources |
| Sorting/filtering large lists | `Dispatchers.Default` | `withContext` in use cases |
| Long copy/move/delete | WorkManager | `CoroutineWorker` (survives process death) |
| DB queries | Room executor | `suspend` DAOs / `Flow` returns |
| UI state updates | Main | `viewModelScope` |

## Error Handling

- Datasources throw typed exceptions (`FileAccessException`, `StorageFullException`, ...).
- Repositories wrap results in `Result<T>` or a sealed `FyleResult` type.
- ViewModels map failures to `UiState.error` (recoverable) or `UiEffect.ShowSnackbar` (transient).
- Never swallow `CancellationException`.
