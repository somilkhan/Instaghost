package dev.instaghost.module.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ApkScanDecisionPrecedenceTest {
    @Test fun missingApksTakePrecedenceOverUnscannedSplitDiagnostics() {
        val inventory = ApkInventory.fromPaths(
            base = "base.apk",
            splits = listOf("missing.config.apk", "present.feature.apk"),
            exists = { it != "missing.config.apk" },
        )

        val plan = ApkScanPlanner.plan(inventory)

        assertEquals(ApkScanDecision.MISSING_APKS_PRESENT, plan.decision)
        assertEquals(ApkScanCoverage.BASE_WITH_MISSING_APKS, plan.coverage)
        assertFalse(plan.usable)
    }
}
