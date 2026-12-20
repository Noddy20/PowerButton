package com.core.storage.preference

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

/** An in-memory [Preference]. [values] holds what was stored, keyed by preference name. */
class FakePreference : Preference {
    val values = MutableStateFlow<Map<String, Any?>>(emptyMap())

    @Suppress("UNCHECKED_CAST")
    override fun <T> getValueFlow(key: PreferencesKey<T>, defaultValue: T): Flow<T> =
        values.map { (it[key.name] as T?) ?: defaultValue }

    override fun <T> getValueBlocking(key: PreferencesKey<T>, defaultValue: T): T =
        runBlocking { getValueFlow(key, defaultValue).first() }

    override suspend fun <T> setValue(key: PreferencesKey<T>, value: T) {
        values.value += key.name to value
    }
}
