package dev.instaghost.module.ui

import android.view.View
import java.util.WeakHashMap

internal class WeakClaimRegistry<T : Any> {
    private val lock = Any()
    private val configured = WeakHashMap<T, Boolean>()

    fun claim(value: T): Boolean = synchronized(lock) {
        if (configured.containsKey(value)) return false
        configured[value] = true
        true
    }
}

/**
 * Tracks menu-entry views already configured during repeated Activity.onResume callbacks.
 * Weak keys prevent retaining destroyed Instagram views.
 */
object MenuEntryRegistry {
    private val registry = WeakClaimRegistry<View>()

    fun claim(view: View): Boolean = registry.claim(view)

    fun clearForTests() = Unit
}
