package com.abbas.note.feature.note.security

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Process-wide "is the app currently unlocked?" flag.
 *
 * Deliberately a plain object rather than composition state: an Activity recreation (rotation,
 * theme/language change) must not force the user to re-enter the passcode, but a process death
 * must — and a process-scoped object gives exactly that, since it is re-initialised to locked
 * whenever the process starts fresh.
 */
object AppLockState {

    /** Whether the user has passed the lock screen during this app session. */
    var isUnlocked by mutableStateOf(false)
        private set

    /** Set when a recreate() is about to happen so the following onStop is not treated as "left the app". */
    private var skipNextLock = false

    fun unlock() {
        skipNextLock = false
        isUnlocked = true
    }

    /** Called when the app leaves the foreground. Consumes a pending [keepUnlockedAcrossRecreate]. */
    fun lock() {
        if (skipNextLock) {
            skipNextLock = false
        } else {
            isUnlocked = false
        }
    }

    /**
     * Marks the next [lock] as a no-op. Used when the Activity intentionally recreates itself
     * (e.g. after a language change), which would otherwise look identical to leaving the app.
     */
    fun keepUnlockedAcrossRecreate() {
        if (isUnlocked) skipNextLock = true
    }
}
