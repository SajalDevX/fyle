# Fyle — File Manager Documentation

Fyle is an Android file manager built with **Jetpack Compose**, **Koin DI**, and an
**event-driven MVI architecture** (StateFlow + SharedFlow).

## Document Index

| Doc | Purpose |
|---|---|
| [01-architecture.md](01-architecture.md) | Layered architecture, MVI pattern, package structure, DI graph |
| [02-roadmap.md](02-roadmap.md) | Phased development plan with milestones and acceptance criteria |
| [03-data-layer.md](03-data-layer.md) | Storage access strategy (SAF/MediaStore), Room schema, repositories |
| [04-ui-flows.md](04-ui-flows.md) | Screens, navigation graph, user flows, state/event contracts |
| [05-file-operations.md](05-file-operations.md) | Copy/move/delete/rename engine, WorkManager jobs, progress & undo |
| [06-permissions.md](06-permissions.md) | Permission matrix per Android version and request strategy |
| [07-testing.md](07-testing.md) | Testing strategy: unit, integration, UI tests |

## Current Tech Stack (already wired)

| Concern | Library | Version |
|---|---|---|
| UI | Jetpack Compose (BOM) | 2026.02.01 |
| DI | Koin | 3.5.6 |
| State | StateFlow / SharedFlow (lifecycle 2.9.4) | — |
| Navigation | navigation-compose | 2.9.8 |
| Local DB | Room (KSP) | 2.7.2 |
| Background | WorkManager | 2.10.3 |
| SAF | androidx.documentfile | 1.1.0 |
| Images | Coil | 2.7.0 |
| Network | Retrofit + kotlinx-serialization | 2.11.0 |
| Permissions | Accompanist Permissions | 0.37.3 |

## Ground Rules

1. **Unidirectional Data Flow only** — UI dispatches events; ViewModel owns state.
2. **No blocking I/O on Main** — all file/DB work behind `Dispatchers.IO` in repositories.
3. **SAF-first storage** — avoid `MANAGE_EXTERNAL_STORAGE` (Play-restricted).
4. **Every long operation is cancellable and reports progress** (WorkManager).
5. **Repository interfaces first** — Koin binds implementations; tests bind fakes.
