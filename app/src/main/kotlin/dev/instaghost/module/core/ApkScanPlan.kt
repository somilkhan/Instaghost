package dev.instaghost.module.core

internal enum class ApkScanCoverage {
    NO_BASE_APK,
    BASE_ONLY,
    BASE_WITH_UNSCANNED_SPLITS,
}

internal enum class ApkScanDecision {
    NO_SCAN_APKS,
    SCAN_BASE_ONLY,
    SPLITS_PRESENT_BUT_UNSCANNED,
}

internal data class ApkScanPlan(
    val baseApk: String?,
    val splitApks: List<String>,
    val scanApks: List<String>,
    val splitScanningSupported: Boolean,
) {
    val requiresSplitSupport: Boolean get() = splitApks.isNotEmpty()
    val usable: Boolean
        get() = scanApks.isNotEmpty() && (!requiresSplitSupport || splitScanningSupported)

    /** The only APK path supported by the current DexKit integration. */
    val primaryScanApk: String?
        get() = scanApks.singleOrNull().takeIf { usable }
    val decision: ApkScanDecision
        get() = when {
            scanApks.isEmpty() -> ApkScanDecision.NO_SCAN_APKS
            requiresSplitSupport && !splitScanningSupported -> ApkScanDecision.SPLITS_PRESENT_BUT_UNSCANNED
            else -> ApkScanDecision.SCAN_BASE_ONLY
        }
    val coverage: ApkScanCoverage
        get() = when {
            baseApk == null -> ApkScanCoverage.NO_BASE_APK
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
            splitScanningSupported = false,
        )
}
