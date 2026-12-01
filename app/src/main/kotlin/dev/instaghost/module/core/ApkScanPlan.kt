package dev.instaghost.module.core

internal enum class ApkScanCoverage {
    NO_BASE_APK,
    BASE_ONLY,
    BASE_WITH_UNSCANNED_SPLITS,
}

internal data class ApkScanPlan(
    val baseApk: String?,
    val splitApks: List<String>,
    val scanApks: List<String>,
    val splitScanningSupported: Boolean,
) {
    val requiresSplitSupport: Boolean get() = splitApks.isNotEmpty()
    val usable: Boolean get() = scanApks.isNotEmpty()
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
