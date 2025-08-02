package pro.denet.task.data.local

import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    const val STORE_NAME = "app_data_store"
    val NODES = stringPreferencesKey("tree_nodes")
}