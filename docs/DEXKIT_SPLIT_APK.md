# DexKit split-APK scan status

## Current behavior

InstaGhost inventories the base APK and installed split APK paths, but the resolver currently passes only the existing base APK to DexKit. Split APKs are reported in diagnostics and are intentionally not treated as scanned.

This is fail-closed behavior:

- no base APK means no DexKit bridge is created;
- missing files are excluded before scanning;
- split presence does not create a false claim that split DEX files were searched.

## Why this is explicit

DexKit bridge creation is currently wired to a single APK path. Passing split paths without verifying the library's multi-APK API could silently miss classes or break bridge initialization. The resolver therefore exposes `requiresSplitSupport` and keeps `splitScanningSupported = false` until an implementation is verified.

## Acceptance criteria for enabling split scanning

1. Confirm the exact DexKit API and version that accepts multiple APK/DEX inputs.
2. Add a pure planner test covering base plus multiple splits.
3. Add resolver integration coverage proving the bridge receives every eligible path.
4. Add a versioned compatibility note and a device validation record.
5. Preserve fail-closed behavior when any required input is missing.

Until those criteria are met, diagnostics must continue to distinguish inventory from actual scan coverage.


### Diagnostic decision codes

Resolver diagnostics now expose a stable scan decision alongside coverage:

- `SCAN_BASE_ONLY`: the base APK is present and no split APKs were found.
- `SPLITS_PRESENT_BUT_UNSCANNED`: the base APK is scanned, but split APK scanning is intentionally disabled.
- `NO_SCAN_APKS`: no existing base APK was available, so resolution fails closed.

These codes are policy identifiers, not proof that split DEX scanning works.