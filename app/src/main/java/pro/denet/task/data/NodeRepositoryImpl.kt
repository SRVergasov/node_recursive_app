package pro.denet.task.data

import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pro.denet.task.data.local.NodeLocalDataSource
import pro.denet.task.domain.entity.NodeModel
import pro.denet.task.domain.repository.NodeRepository
import javax.inject.Inject
import kotlin.collections.plus

@ViewModelScoped
class NodeRepositoryImpl @Inject constructor(
    private val nodeLocalDataSource: NodeLocalDataSource,
) : NodeRepository {

    private val _rootNode = MutableStateFlow<NodeModel>(NodeModel())
    override val rootNode: StateFlow<NodeModel> = _rootNode.asStateFlow()

    override suspend fun addNode(parentId: String) {
        val newNode = NodeModel(parentId = parentId)
        _rootNode.update { currentRoot ->
            if (currentRoot.id == parentId) {
                currentRoot.copy(children = (currentRoot.children + newNode) as MutableList<NodeModel>)
            } else {
                updateNodeInTree(currentRoot, parentId) { parent ->
                    parent.copy(children = (parent.children + newNode) as MutableList<NodeModel>)
                }
            }
        }
    }

    override suspend fun getRootNode(): NodeModel = _rootNode.value

    override suspend fun deleteNode(nodeId: String) {
        _rootNode.update { currentRoot ->
            if (currentRoot.id == nodeId) {
                currentRoot
            } else {
                removeNodeFromTree(currentRoot, nodeId)
            }
        }
    }

    override suspend fun saveTree() {
        nodeLocalDataSource.saveNodes(_rootNode.value)
    }

    override suspend fun loadTree() {
        _rootNode.update { nodeLocalDataSource.loadTree() ?: NodeModel() }

    }

    private fun removeNodeFromTree(root: NodeModel, targetId: String): NodeModel {
        return root.copy(
            children = root.children
                .filterNot { it.id == targetId }
                .map { removeNodeFromTree(it, targetId) }
                .toMutableList()
        )
    }

    private fun updateNodeInTree(root: NodeModel, targetId: String, update: (NodeModel) -> NodeModel): NodeModel {
        return if (root.id == targetId) {
            update(root)
        } else {
            root.copy(
                children = root.children.map {
                    updateNodeInTree(it, targetId, update)
                }.toMutableList()
            )
        }
    }
}