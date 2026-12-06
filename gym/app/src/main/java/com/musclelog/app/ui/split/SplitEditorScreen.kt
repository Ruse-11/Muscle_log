package com.musclelog.app.ui.split

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Lists the days of one split. Tap a day to edit its muscles and exercises. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitEditorScreen(
    onBack: () -> Unit,
    onOpenDay: (splitId: String, dayIndex: Int) -> Unit,
    viewModel: SplitViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val split = state.split
    var confirmDelete by remember { mutableStateOf(false) }
    var dayToDelete by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit split") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (split != null && !split.isPreset) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete split")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (split == null) {
            if (state.loaded) {
                Text("This split no longer exists.", modifier = Modifier.padding(padding).padding(16.dp))
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (split.isPreset) {
                    Text(split.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                } else {
                    // Local text state: saving every keystroke and re-reading it made the cursor jump.
                    var name by rememberSaveable(split.id) { mutableStateOf(split.name) }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(30); viewModel.renameSplit(name) },
                        singleLine = true,
                        label = { Text("Split name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                Text(
                    "Each day has its own target muscles and exercises. Tap a day to set them up.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            itemsIndexed(split.days) { index, day ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDay(split.id, index) }
                ) {
                    Row(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                            Text(day.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${day.muscleCodes.size} muscle groups · ${day.exerciseIds.size} exercises",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { dayToDelete = index }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete ${day.name}")
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(end = 8.dp))
                    }
                }
            }
            item {
                OutlinedButton(onClick = viewModel::addDay, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Add day")
                }
            }
        }
    }

    dayToDelete?.let { index ->
        val day = state.split?.days?.getOrNull(index)
        AlertDialog(
            onDismissRequest = { dayToDelete = null },
            title = { Text("Delete ${day?.name ?: "day"}?") },
            text = { Text("Its muscles and ${day?.exerciseIds?.size ?: 0} exercises are removed from this split. Logged workouts are not affected.") },
            confirmButton = {
                TextButton(onClick = { dayToDelete = null; viewModel.removeDay(index) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { dayToDelete = null }) { Text("Cancel") } }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this split?") },
            text = { Text("The split and its days are removed. Your logged workouts are not affected.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.deleteSplit(onBack) }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}
