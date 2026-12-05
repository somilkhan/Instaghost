package dev.instaghost.module.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeakClaimRegistryTest {
    @Test fun claimsEachTargetOnlyOnce() {
        val registry = WeakClaimRegistry<Any>()
        val target = Any()

        assertTrue(registry.claim(target))
        assertFalse(registry.claim(target))
        assertTrue(registry.claim(Any()))
    }
}
