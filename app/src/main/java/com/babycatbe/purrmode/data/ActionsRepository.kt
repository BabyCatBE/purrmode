package com.babycatbe.purrmode.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.preferences: DataStore<Preferences> by preferencesDataStore(name = "purrmode")

/** Single source of truth for the actions. Small data set, stored as JSON in DataStore. */
class ActionsRepository private constructor(context: Context) {

    private val store = context.applicationContext.preferences
    private val key = stringPreferencesKey("actions_v1")

    val actions: Flow<List<AudioAction>> = store.data.map { AudioAction.listFromJson(it[key]) }

    suspend fun read(): List<AudioAction> = actions.first()

    suspend fun find(id: String): AudioAction? = actions.first().firstOrNull { it.id == id }

    /** Inserts or replaces by id. */
    suspend fun save(action: AudioAction) = write { list ->
        if (list.any { it.id == action.id }) list.map { if (it.id == action.id) action else it }
        else list + action
    }

    suspend fun delete(id: String) = write { list -> list.filterNot { it.id == id } }

    suspend fun newId(): String = UUID.randomUUID().toString()

    private suspend fun write(transform: (List<AudioAction>) -> List<AudioAction>) {
        store.edit { prefs ->
            val current = AudioAction.listFromJson(prefs[key])
            prefs[key] = AudioAction.listToJson(transform(current))
        }
    }

    companion object {
        @Volatile
        private var instance: ActionsRepository? = null

        fun get(context: Context): ActionsRepository =
            instance ?: synchronized(this) {
                instance ?: ActionsRepository(context).also { instance = it }
            }
    }
}
