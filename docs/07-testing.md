# 07 — Testing Strategy

## Test Pyramid

```mermaid
flowchart TD
    UI["UI tests (few)<br/>compose-ui-test — critical flows"] --> INT["Integration (some)<br/>Room DAOs, Worker, SAF on device"]
    INT --> UNIT["Unit tests (many)<br/>ViewModels, UseCases, Repositories with fakes"]
```

## Additional Test Dependencies (add when Phase 1 starts)

```toml
[versions]
coroutinesTest = "1.9.0"
turbine = "1.2.0"
mockk = "1.13.16"
koinTest = "3.5.6"
roomTesting = "2.7.2"
workTesting = "2.10.3"

[libraries]
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutinesTest" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
koin-test = { group = "io.insert-koin", name = "koin-test-junit4", version.ref = "koinTest" }
androidx-room-testing = { group = "androidx.room", name = "room-testing", version.ref = "roomTesting" }
androidx-work-testing = { group = "androidx.work", name = "work-testing", version.ref = "workTesting" }
```

## Layer-by-Layer Approach

### ViewModels (JVM unit tests)

- Inject fake repositories + `StandardTestDispatcher` via `Dispatchers.setMain`.
- Assert `uiState` transitions and `uiEffects` emissions with **Turbine**:

```kotlin
@Test
fun `open directory updates entries`() = runTest {
    val vm = BrowserViewModel(FakeFileRepository(tree))
    vm.uiState.test {
        vm.onEvent(BrowserUiEvent.Open(dirItem))
        assertThat(awaitItem().entries).hasSize(3)
    }
}
```

### Repositories / UseCases (JVM unit tests)

- Datasources mocked with **MockK**; verify dispatcher usage by injecting
  `UnconfinedTestDispatcher` through the Koin `named("io")` qualifier.
- Sorting/conflict-resolution logic = pure functions → table-driven tests.

### Room DAOs (instrumented, `androidTest`)

- `Room.inMemoryDatabaseBuilder` — test trash purge queries, grant CRUD.
- Migration tests with `MigrationTestHelper` once schema v2 exists.

### FileOperationWorker (instrumented)

- `work-testing`'s `TestListenableWorkerBuilder` + temp dirs in `filesDir`.
- Scenarios: happy copy, cancel mid-way, storage full, conflict KEEP_BOTH.

### SAF integration (instrumented, few)

- Use app-private `getExternalFilesDir` trees wrapped in `DocumentFile.fromFile`
  to exercise the SafDataSource without needing a manual picker grant.

### Compose UI (instrumented, critical paths only)

- `createAndroidComposeRule<MainActivity>` + Koin test module overrides.
- Flows: browse & open, selection mode + delete + undo, permission gate fallback.

## Commands

```bash
./gradlew :app:testDebugUnitTest            # JVM unit tests
./gradlew :app:connectedDebugAndroidTest    # instrumented (device/emulator)
./gradlew :app:assembleDebug                # build gate
```

## Quality Gates (CI-ready)

| Gate | Tool | When |
|---|---|---|
| Build passes | `assembleDebug` | every PR |
| Unit tests green | `testDebugUnitTest` | every PR |
| No main-thread I/O | StrictMode (debug builds, penaltyLog) | manual/dogfood |
| Lint clean | `:app:lintDebug` | every PR |
| Instrumented smoke | `connectedDebugAndroidTest` | pre-release |
