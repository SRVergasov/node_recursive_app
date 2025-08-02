package pro.denet.task.domain.repository

import kotlinx.coroutines.flow.StateFlow
import pro.denet.task.domain.entity.NodeModel

interface NodeRepository {
    val rootNode: StateFlow<NodeModel>

    suspend fun getRootNode(): NodeModel
    suspend fun addNode(parentId: String)
    suspend fun deleteNode(nodeId: String)
    suspend fun saveTree()
    suspend fun loadTree()
}