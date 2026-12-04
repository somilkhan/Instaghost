package dev.instaghost.module.ui

/**
 * Prevents duplicate transient UI surfaces for the same owner while allowing
 * the previous surface to be released after dismissal.
 */
internal class DialogGate<T : Any> {
    private val lock = Any()
    private val active = java.util.WeakHashMap<T, Boolean>()

    fun tryEnter(owner: T): Boolean = synchronized(lock) {
        if (active.containsKey(owner)) return false
        active[owner] = true
        true
    }

    fun leave(owner: T) = synchronized(lock) {
        active.remove(owner)
    }
}
