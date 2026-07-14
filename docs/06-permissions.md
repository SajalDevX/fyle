# 06 — Permissions Strategy

## Guiding Principle

**SAF-first.** The Storage Access Framework needs *no runtime permission* —
the system picker itself is the consent. Media permissions are only needed for
the fast MediaStore category views.

## Permission Matrix by Android Version

| Capability | API 23–28 | API 29–32 | API 33+ | API 34+ |
|---|---|---|---|---|
| Browse user-picked tree (SAF) | ✅ no perm | ✅ no perm | ✅ no perm | ✅ no perm |
| App-private dirs | ✅ no perm | ✅ no perm | ✅ no perm | ✅ no perm |
| MediaStore read (categories) | `READ_EXTERNAL_STORAGE` | `READ_EXTERNAL_STORAGE` | `READ_MEDIA_IMAGES/VIDEO/AUDIO` | + partial access (`READ_MEDIA_VISUAL_USER_SELECTED`) |
| Modify others' media | `WRITE_EXTERNAL_STORAGE` | `createWriteRequest` intent | `createWriteRequest` intent | same |
| All-files access | n/a | `MANAGE_EXTERNAL_STORAGE` ⚠️ | ⚠️ Play-restricted | ⚠️ Play-restricted |

Current manifest already declares: `READ_MEDIA_*` (API 33+),
`READ_EXTERNAL_STORAGE maxSdkVersion=32`, `INTERNET`.
`MANAGE_EXTERNAL_STORAGE` is intentionally commented out.

## Runtime Request Flow (Accompanist)

```mermaid
flowchart TD
    OPEN["User opens a Category screen"] --> CHECK{Permission state?}
    CHECK -->|granted| LOAD["Query MediaStore"]
    CHECK -->|partial - API 34+| LOAD2["Query granted subset<br/>+ 'Manage selection' button"]
    CHECK -->|not asked| RAT["Show rationale UI inline"]
    RAT --> REQ["launchMultiplePermissionRequest()"]
    REQ -->|granted| LOAD
    REQ -->|denied| FALLBACK["Fallback: offer SAF picker instead"]
    CHECK -->|permanently denied| SETTINGS["Button → app settings"]
```

```kotlin
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MediaPermissionGate(content: @Composable () -> Unit) {
    val permissions = rememberMultiplePermissionsState(
        if (Build.VERSION.SDK_INT >= 33) listOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO,
        ) else listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    )
    // gate content on permissions.allPermissionsGranted / shouldShowRationale
}
```

## Android 14+ Selected Photos Access

When the user grants *partial* access:
- Detect via `READ_MEDIA_VISUAL_USER_SELECTED` granted but `READ_MEDIA_IMAGES` denied.
- Show only the user-selected subset + a persistent "Manage selection" affordance
  that re-launches the permission request.
- Never loop the request on every resume (Play policy violation).

## MANAGE_EXTERNAL_STORAGE Decision

> [!WARNING]
> Keep it **out** unless the product decision is that Fyle *is* a
> general-purpose file manager distributed on Play. File managers are one of
> the few allowed categories, but require a Play Console declaration + review.

If later enabled:
1. Uncomment the manifest entry.
2. Add settings-screen intent: `ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`.
3. Check via `Environment.isExternalStorageManager()`.
4. File the Play Console declaration before release.

## Checklist per Release

- [ ] No permission requested before the feature needing it is used (contextual asks).
- [ ] Every denial path has a working fallback (SAF picker).
- [ ] Partial access (API 34) shows manage-selection UI.
- [ ] `adb shell appops` tested for revoked-while-running behaviour.
