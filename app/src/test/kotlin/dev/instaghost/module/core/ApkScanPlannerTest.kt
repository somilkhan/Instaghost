package dev.instaghost.module.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkScanPlannerTest {
    @Test fun splitInventoryFailsClosedUntilMultiApkDexKitIsVerified() {
        val inventory = ApkInventory.fromPaths("base.apk", listOf("config.arm64.apk", "feature.apk"), { true })
        val plan = ApkScanPlanner.plan(inventory)
        assertEquals(listOf("base.apk"), plan.scanApks)
        assertEquals(2, plan.splitApks.size)
        assertEquals(0, plan.missingApkCount)
        assertTrue(plan.requiresSplitSupport)
        assertFalse(plan.splitScanningSupported)
        assertFalse(plan.usable)
        assertEquals(ApkScanCoverage.BASE_WITH_UNSCANNED_SPLITS, plan.coverage)
        assertEquals(ApkScanDecision.SPLITS_PRESENT_BUT_UNSCANNED, plan.decision)
        assertEquals(null, plan.primaryScanApk)
    }

    @Test fun baseOnlyInventoryReportsCompleteBaseCoverage() {
        val inventory = ApkInventory.fromPaths("base.apk", emptyList(), { true })
        val plan = ApkScanPlanner.plan(inventory)
        assertEquals(0, plan.missingApkCount)
        assertEquals(ApkScanCoverage.BASE_ONLY, plan.coverage)
        assertEquals(ApkScanDecision.SCAN_BASE_ONLY, plan.decision)
        assertTrue(plan.usable)
        assertEquals("base.apk", plan.primaryScanApk)
    }

    @Test fun noBaseMeansNoUsableScanPlan() {
        val inventory = ApkInventory.fromPaths(null, listOf("feature.apk"), { true })
        val plan = ApkScanPlanner.plan(inventory)
        assertTrue(plan.scanApks.isEmpty())
        assertFalse(plan.usable)
        assertTrue(plan.requiresSplitSupport)
        assertEquals(ApkScanCoverage.NO_BASE_APK, plan.coverage)
        assertEquals(ApkScanDecision.NO_SCAN_APKS, plan.decision)
        assertEquals(null, plan.primaryScanApk)
    }

    @Test fun missingSplitIsNotReportedAsBaseOnly() {
        val inventory = ApkInventory.fromPaths("base.apk", listOf("missing.config.apk"), { it == "base.apk" })
        val plan = ApkScanPlanner.plan(inventory)
        assertEquals(1, plan.missingApkCount)
        assertEquals(ApkScanCoverage.BASE_WITH_MISSING_APKS, plan.coverage)
        assertEquals(ApkScanDecision.MISSING_APKS_PRESENT, plan.decision)
        assertFalse(plan.usable)
        assertEquals(null, plan.primaryScanApk)
    }

    @Test fun multiApkPlanCannotUseSinglePathBridgeEvenWhenSplitSupportFlagIsEnabled() {
        val plan = ApkScanPlan(
            baseApk = "base.apk",
            splitApks = listOf("config.arm64.apk"),
            scanApks = listOf("base.apk", "config.arm64.apk"),
            missingApkCount = 0,
            splitScanningSupported = true,
        )
        assertFalse(plan.usable)
        assertEquals(null, plan.primaryScanApk)
    }
}
