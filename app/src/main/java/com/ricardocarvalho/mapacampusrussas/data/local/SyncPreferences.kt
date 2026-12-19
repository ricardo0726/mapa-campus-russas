package com.ricardocarvalho.mapacampusrussas.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Horário da última sincronização concluída, em milissegundos desde a época Unix. */
class SyncPreferences @Inject constructor(
    private val store: DataStore<Preferences>
) {
    private val lastSync = longPreferencesKey("last_successful_sync_millis")

    suspend fun getLastSyncTimestamp(): Long? = store.data.first()[lastSync]

    /** Registrar somente depois de confirmar a atualização do catálogo no Room. */
    suspend fun recordSuccessfulSync(timestampMillis: Long) {
        store.edit { it[lastSync] = timestampMillis }
    }
}
