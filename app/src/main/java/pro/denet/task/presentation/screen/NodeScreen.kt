package pro.denet.task.presentation.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import pro.denet.task.domain.entity.NodeModel
import pro.denet.task.presentation.components.LoadingIndicator
import pro.denet.task.presentation.viewmodel.TreeViewModel
import pro.denet.task.presentation.viewmodel.TreeViewModel.TreeEvent

@Composable
fun NodeScreen() {
    val viewModel: TreeViewModel = hiltViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.onEach { event ->
            when (event) {
                TreeEvent.NavigateUp -> {
                    viewModel.onBackClick()
                }
                is TreeEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }.flowWithLifecycle(lifecycle).launchIn(this)
    }

    if (uiState.currentNode == null) {
        LoadingIndicator()
    } else {
        NodeContent(
            nodeModel = uiState.currentNode,
            onNodeClick = { viewModel.onNodeClick(it) },
            onAddClick = { viewModel.onAddNode(it) },
            onDeleteClick = { viewModel.onDeleteNode(it) },
            onBackClick = { viewModel.onBackClick() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NodeContent(
    nodeModel: NodeModel,
    onNodeClick: (String) -> Unit,
    onAddClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(nodeModel.name, fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddClick(nodeModel.id) }) {
                Icon(Icons.Filled.Add, "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (nodeModel.parentId != null) {
                Row {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, "Back")
                    }

                    IconButton(onClick = { onDeleteClick(nodeModel.id) }) {
                        Icon(Icons.Filled.Delete, "Delete")
                    }
                }
            }

            LazyColumn (
                modifier = Modifier.padding(end = 48.dp)
            ){
                items(nodeModel.children) { child ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNodeClick(child.id) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(child.name, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onDeleteClick(child.id) }) {
                            Icon(Icons.Filled.Delete, "Delete")
                        }
                    }
                }
            }
        }
    }
}