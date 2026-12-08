package dev.instaghost.module.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MainActivityAccessibilityTest {
    @Test fun tabAccessibilityLabelIncludesSelectionState() {
        assertEquals("Health tab, selected", MainActivity().tabAccessibilityLabel("Health", true))
        assertEquals("Health tab", MainActivity().tabAccessibilityLabel("Health", false))
    }
}
