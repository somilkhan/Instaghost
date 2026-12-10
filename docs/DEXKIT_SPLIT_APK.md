# DexKit split-APK scan status

## Current behavior

InstaGhost inventories the base APK and installed split APK paths, but the resolver currently passes only the existing base APK to DexKit. Split APKs are reported in diagnostics and are intentionally not treated as scanned.

This is fail-closed behavior:

- no base APK means no DexKit bridge is created;
- missing files are excluded before scanning;
- any missing APK entry keeps the plan fail-closed and is reported separately;
- split presence does not create a false claim that split DEX files were searched.

## Dependency and API boundary

The module currently pins `org.luckypray:dexkit:2.0.2` in `app/build.gradle.kts`. The upstream DexKit 2.0 usage documentation shows bridge creation from a single APK path:

```kotlin
DexKitBridge.create(apkPath)
```

No multi-path bridge API has been verified for the pinned artifact. Do not infer multi-APK support from Android's split APK model alone. Any future change must first confirm the exact public API and artifact version, then prove behavior with tests and a device validation record.

## Why this is explicit

DexKit bridge creation is currently wired to a single APK path. Passing split paths without verifying the library's multi-APK API could silently miss classes or break bridge initialization. The resolver therefore exposes `requiresSplitSupport` and keeps `splitScanningSupported = false` until an implementation is verified.

## Acceptance criteria for enabling split scanning

1. Confirm the exact DexKit API and version that accepts multiple APK/DEX inputs.
2. Add a pure planner test covering base plus multiple splits.
3. Add resolver integration coverage proving the bridge receives every eligible path.
4. Add a versioned compatibility note and a device validation record.
5. Preserve fail-closed behavior when any required input is missing.
6. Update the pinned dependency and record the API change in the Instagram update workflow.

Until those criteria are met, diagnostics must continue to distinguish inventory from actual scan coverage.

### Diagnostic decision codes

Resolver diagnostics now expose a stable scan decision alongside coverage:

- `SCAN_BASE_ONLY`: the base APK is present and no split APKs were found.
- `SPLITS_PRESENT_BUT_UNSCANNED`: the base APK is scanned, but split APK scanning is intentionally disabled.
- `NO_SCAN_APKS`: no existing base APK was available, so resolution fails closed.
- `MISSING_APKS_PRESENT`: the inventory referenced one or more missing APK files, so the resolver refuses partial coverage.

When multiple conditions are true, `MISSING_APKS_PRESENT` wins over split-related diagnostics. This keeps partial-install failures distinct from a complete base-only scan and prevents misleading coverage claims.

These codes are policy identifiers, not proof that split DEX scanning works.
