package pro.denet.task.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pro.denet.task.domain.entity.NodeModel
import pro.denet.task.domain.repository.NodeRepository
import javax.inject.Inject

@HiltViewModel
class TreeViewModel @Inject constructor(
    private val repository: NodeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TreeEvent>()
    val events: SharedFlow<TreeEvent> = _events.asSharedFlow()

    data class UiState(
        val currentNode: NodeModel? = null,
        val isLoading: Boolean = false,
    )

    sealed class TreeEvent {
        data object NavigateUp : TreeEvent()
        data class ShowError(val message: String) : TreeEvent()
    }

    init {
        viewModelScope.launch {
            repository.loadTree()
            subscribeOnNodeTree()
        }
    }

    fun onBackClick() = viewModelScope.launch {
        val currentNode = _uiState.value.currentNode
        if (currentNode != null) {
            val parentNode = findNodeInTree(
                repository.getRootNode(),
                currentNode.parentId
                    ?: throw IllegalStateException("Cannot navigate back from root")
            )
            _uiState.update {
                it.copy(
                    currentNode = parentNode
                )
            }
        }
    }

    fun onAddNode(parentId: String) = viewModelScope.launch() {
        repository.addNode(parentId)
        repository.saveTree()
    }

    fun onDeleteNode(nodeId: String) = viewModelScope.launch {
        try {
            if (_uiState.value.currentNode?.id == nodeId) {
                onBackClick()
            }
            repository.deleteNode(nodeId)
            repository.saveTree()
        } catch (e: Exception) {
            _events.emit(TreeEvent.ShowError("Failed to delete node"))
        }
    }

    fun onNodeClick(nodeId: String) {
        val currentNode = _uiState.value.currentNode
        if (currentNode == null) return
        _uiState.update {
            it.copy(
                currentNode = findNodeInTree(currentNode, nodeId)
            )
        }
    }

    private fun findNodeInTree(root: NodeModel, targetId: String): NodeModel? {
        if (root.id == targetId) return root
        root.children.forEach { child ->
            findNodeInTree(child, targetId)?.let { return it }
        }
        return null
    }

    private fun subscribeOnNodeTree() = viewModelScope.launch {
        repository.rootNode.collect { newRoot ->
            if (_uiState.value.currentNode == null) {
                _uiState.update { it.copy(currentNode = newRoot) }
            } else {
                _uiState.value.currentNode?.id?.let { currentNodeId ->
                    _uiState.update {
                        it.copy(
                            currentNode = findNodeInTree(
                                newRoot,
                                currentNodeId
                            )
                        )
                    }
                }
            }
        }
    }
}