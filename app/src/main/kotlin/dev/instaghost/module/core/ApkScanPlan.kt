package dev.instaghost.module.core

internal enum class ApkScanCoverage {
    NO_BASE_APK,
    BASE_ONLY,
    BASE_WITH_UNSCANNED_SPLITS,
    BASE_WITH_MISSING_APKS,
}

internal enum class ApkScanDecision {
    NO_SCAN_APKS,
    SCAN_BASE_ONLY,
    SPLITS_PRESENT_BUT_UNSCANNED,
    MISSING_APKS_PRESENT,
}

internal data class ApkScanPlan(
    val baseApk: String?,
    val splitApks: List<String>,
    val scanApks: List<String>,
    val missingApkCount: Int,
    val splitScanningSupported: Boolean,
) {
    val requiresSplitSupport: Boolean get() = splitApks.isNotEmpty()

    /**
     * True only when the current DexKit bridge can consume the complete plan.
     *
     * The pinned integration creates one bridge from one APK path, so a future
     * multi-APK plan must not become usable until the bridge API is updated too.
     */
    val usable: Boolean
        get() = missingApkCount == 0 &&
            scanApks.size == 1 &&
            (!requiresSplitSupport || splitScanningSupported)

    /** The only APK path supported by the current DexKit integration. */
    val primaryScanApk: String?
        get() = scanApks.singleOrNull().takeIf { usable }

    val decision: ApkScanDecision
        get() = when {
            scanApks.isEmpty() -> ApkScanDecision.NO_SCAN_APKS
            missingApkCount > 0 -> ApkScanDecision.MISSING_APKS_PRESENT
            requiresSplitSupport && !splitScanningSupported -> ApkScanDecision.SPLITS_PRESENT_BUT_UNSCANNED
            else -> ApkScanDecision.SCAN_BASE_ONLY
        }

    val coverage: ApkScanCoverage
        get() = when {
            baseApk == null -> ApkScanCoverage.NO_BASE_APK
            missingApkCount > 0 -> ApkScanCoverage.BASE_WITH_MISSING_APKS
            splitApks.isEmpty() -> ApkScanCoverage.BASE_ONLY
            else -> ApkScanCoverage.BASE_WITH_UNSCANNED_SPLITS
        }
}

internal object ApkScanPlanner {
    fun plan(inventory: ApkInventory.Inventory): ApkScanPlan =
        ApkScanPlan(
            baseApk = inventory.base,
            splitApks = inventory.splits,
            scanApks = listOfNotNull(inventory.base),
            missingApkCount = inventory.missing,
            splitScanningSupported = false,
        )
}
