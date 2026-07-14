package com.abbas.core.data.reopsitory

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Preference key for the cached Pro entitlement. Stored in the shared user-settings DataStore. */
object ProKeys {
    val IS_PRO = booleanPreferencesKey("is_pro")
}

@Singleton
class DefaultProRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : ProRepository {

    private val dataStore = context.userSettingsDataStore

    override val isPro: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[ProKeys.IS_PRO] ?: false
    }

    override suspend fun setPro(isPro: Boolean) {
        dataStore.edit { it[ProKeys.IS_PRO] = isPro }
    }
}
