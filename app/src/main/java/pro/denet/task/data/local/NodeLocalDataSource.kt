package pro.denet.task.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import pro.denet.task.data.local.dto.NodeDto
import pro.denet.task.data.toDto
import pro.denet.task.data.toNode
import pro.denet.task.domain.entity.NodeModel
import pro.denet.task.presentation.dataStore
import javax.inject.Inject

@ViewModelScoped
class NodeLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    suspend fun saveNodes(nodeModel: NodeModel) {
        val allNodes = flattenTree(nodeModel)
        val dtoList = allNodes.map { it.toDto() }
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.NODES] = Json.encodeToString(dtoList)
        }
    }

    suspend fun loadTree(): NodeModel? {
        val serialized = context.dataStore.data.first()[PreferencesKeys.NODES]
        return if (serialized != null) {
            val dtoList = Json.decodeFromString<List<NodeDto>>(serialized)
            rebuildTree(dtoList)
        } else {
            null
        }
    }

    private fun flattenTree(root: NodeModel): List<NodeModel> {
        val nodeModels = mutableListOf<NodeModel>()
        nodeModels.add(root)
        root.children.forEach { child ->
            nodeModels.addAll(flattenTree(child))
        }
        return nodeModels
    }

    private fun rebuildTree(dtos: List<NodeDto>): NodeModel {
        val nodesMap = dtos.associate { dto ->
            dto.id to dto.toNode()
        }
        nodesMap.values.forEach { node ->
            node.parentId?.let { parentId ->
                nodesMap[parentId]?.children?.add(node)
            }
        }
        return nodesMap.values.first() { it.parentId == null }
    }
}