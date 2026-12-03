package dev.instaghost.module.ui

import android.view.View
import java.util.WeakHashMap

/**
 * Tracks menu-entry views already configured during repeated Activity.onResume callbacks.
 * Weak keys prevent retaining destroyed Instagram views.
 */
object MenuEntryRegistry {
    private val lock = Any()
    private val configured = WeakHashMap<View, Boolean>()

    fun claim(view: View): Boolean = synchronized(lock) {
        if (configured.containsKey(view)) return false
        configured[view] = true
        true
    }

    fun clearForTests() = synchronized(lock) { configured.clear() }
}
