package com.orientlock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeDataStore(
    initial: Preferences = emptyPreferences(),
) : DataStore<Preferences> {

    private val state = MutableStateFlow(initial)

    private val writeMutex = Mutex()

    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences = writeMutex.withLock {
        val updated = transform(state.value)
        state.value = updated
        updated
    }

    fun putRaw(key: Preferences.Key<Int>, value: Int) {
        val mutable = state.value.toMutablePreferences()
        mutable[key] = value
        state.value = mutable.toPreferences()
    }
}
