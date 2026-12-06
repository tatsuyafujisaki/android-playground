package com.github.tatsuyafujisaki.androidplayground.sample.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object PreferencesDataStoreSample {
    suspend fun <T> get(
        context: Context,
        key: Preferences.Key<T>,
        defaultValue: T,
    ) = context.dataStore.data.map { it[key] ?: defaultValue }.first()

    suspend fun <T> set(
        context: Context,
        key: Preferences.Key<T>,
        value: T,
    ) = try {
        context.dataStore.edit { it[key] = value }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }

    suspend fun <T> remove(
        context: Context,
        key: Preferences.Key<T>,
    ) = try {
        context.dataStore.edit { it.remove(key) }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }
}
