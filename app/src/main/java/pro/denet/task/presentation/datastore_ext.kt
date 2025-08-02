package pro.denet.task.presentation

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import pro.denet.task.data.local.PreferencesKeys

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PreferencesKeys.STORE_NAME)