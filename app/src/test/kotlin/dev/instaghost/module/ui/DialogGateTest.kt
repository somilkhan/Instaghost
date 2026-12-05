package dev.instaghost.module.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DialogGateTest {
    @Test
    fun blocksDuplicateSurfaceUntilReleased() {
        val gate = DialogGate<Any>()
        val owner = Any()

        assertTrue(gate.tryEnter(owner))
        assertFalse(gate.tryEnter(owner))

        gate.leave(owner)

        assertTrue(gate.tryEnter(owner))
    }

    @Test
    fun repeatedLeaveIsSafeAndAllowsReentry() {
        val gate = DialogGate<Any>()
        val owner = Any()

        assertTrue(gate.tryEnter(owner))
        gate.leave(owner)
        gate.leave(owner)

        assertTrue(gate.tryEnter(owner))
    }
}
