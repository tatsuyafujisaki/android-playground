package com.github.tatsuyafujisaki.androidplayground.sample.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

object PreferencesDataStoreSample {
    fun <T> get(
        context: Context,
        key: Preferences.Key<T>,
        defaultValue: T,
    ): Flow<T> = context.dataStore.data
        .catch {
            if (it is IOException) {
                emit(emptyPreferences())
            } else {
                throw it
            }
        }
        .map { it[key] ?: defaultValue }

    suspend fun <T> set(
        context: Context,
        key: Preferences.Key<T>,
        value: T,
    ): Boolean = try {
        context.dataStore.edit { it[key] = value }
        true
    } catch (_: IOException) {
        false
    }

    suspend fun <T> remove(
        context: Context,
        key: Preferences.Key<T>,
    ): Boolean = try {
        context.dataStore.edit { it.remove(key) }
        true
    } catch (_: IOException) {
        false
    }
}
