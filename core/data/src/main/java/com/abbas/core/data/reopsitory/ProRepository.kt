package com.abbas.core.data.reopsitory

import kotlinx.coroutines.flow.Flow

/**
 * Exposes and persists the user's Pro (paid subscription) entitlement.
 *
 * The source of truth is Cafe Bazaar; this repository caches the last known state locally so the
 * UI can gate features without a round-trip on every check.
 */
interface ProRepository {

    /** Emits true while the user has an active Pro subscription. */
    val isPro: Flow<Boolean>

    suspend fun setPro(isPro: Boolean)
}
