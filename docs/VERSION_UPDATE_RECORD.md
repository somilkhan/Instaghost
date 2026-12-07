# Version update record

Use one record per Instagram APK build. A version is not supported merely because the project compiles.

## Required fields

- **Instagram version name/code:** exact package metadata.
- **APK inventory:** base APK present, split count, and missing-file count.
- **Module commit:** exact InstaGhost commit tested.
- **DexKit dependency:** exact artifact version and bridge API used.
- **Resolver evidence:** anchor set, candidate count, cache behavior, and sanitized failure category.
- **Build evidence:** unit tests, lint, and debug APK workflow run URLs.
- **Device evidence:** Android release/API, device model, module scope, launch result, and menu-entry result.
- **Status:** `pending`, `unsupported`, or `validated`.

## Status rules

- **pending:** code and CI evidence exist, but device validation is incomplete.
- **unsupported:** the resolver is expected to fail closed for the build, or required evidence is missing.
- **validated:** all required fields are filled and the exact APK/module combination was exercised on a test device.

Do not write `validated` from source inspection, a successful build, or a base-APK-only scan when installed split APKs are present.

## Split-APK evidence

For split installs, record both:

1. the inventory observed from `ApplicationInfo`; and
2. the APKs actually passed to DexKit.

If the current integration scans only the base APK, keep the version `pending` or `unsupported` and use the resolver decision code `SPLITS_PRESENT_BUT_UNSCANNED`. Do not infer split DEX coverage from the inventory alone.

## Suggested record

```yaml
instagram:
  version_name: "<name>"
  version_code: "<code>"
  apk_date: "<YYYY-MM-DD>"
  base_present: true
  split_count: 0
module:
  commit: "<sha>"
  dexkit: "org.luckypray:dexkit:<version>"
evidence:
  resolver: "pending|complete"
  ci_run: "<url>"
  device: "pending|complete"
status: "pending"
```
