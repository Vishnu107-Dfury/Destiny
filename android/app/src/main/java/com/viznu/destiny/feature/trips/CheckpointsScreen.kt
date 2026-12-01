package com.viznu.destiny.feature.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.ui.components.DestinyTopAppBar

/**
 * Part 6: Editable Checkpoint System – Private Travel Only
 */
@Composable
fun CheckpointsScreen(
    tripName: String,
    checkpoints: List<RouteCheckpoint>,
    onAddCheckpoint: (name: String, notes: String) -> Unit,
    onUpdateCheckpoint: (id: String, name: String, notes: String) -> Unit,
    onRemoveCheckpoint: (id: String) -> Unit,
    onMoveCheckpoint: (id: String, moveUp: Boolean) -> Unit,
    onToggleCompleted: (id: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var newName by remember { mutableStateOf("") }
    var newNotes by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    var editingCheckpoint by remember { mutableStateOf<RouteCheckpoint?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Route Checkpoints",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tripName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Mark stops as visited, reorder your route, or add notes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            checkpoints.forEachIndexed { idx, cp ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        1.dp,
                        if (cp.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleCompleted(cp.id) }) {
                            Icon(
                                imageVector = if (cp.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Toggle Visited",
                                tint = if (cp.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Stop ${idx + 1}: ${cp.name}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (cp.notes.isNotBlank()) {
                                Text(cp.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (cp.distanceFromStartKm > 0) {
                                Text("~${cp.distanceFromStartKm.toInt()} km • ~${cp.etaMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = { editingCheckpoint = cp }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onMoveCheckpoint(cp.id, true) }) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Up", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onMoveCheckpoint(cp.id, false) }) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Down", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onRemoveCheckpoint(cp.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it; inputError = null },
                label = { Text("New Checkpoint Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = newNotes,
                onValueChange = { newNotes = it },
                label = { Text("Notes (food, fuel, viewpoint)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            if (inputError != null) {
                Text(inputError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    val check = InputValidator.validateTitleOrDescription(newName, "Checkpoint name")
                    if (!check.isValid) {
                        inputError = check.errorMessage
                    } else {
                        onAddCheckpoint(newName.trim(), newNotes.trim())
                        newName = ""
                        newNotes = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add Checkpoint")
            }
        }
    }

    editingCheckpoint?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.name) }
        var editNotes by remember(target.id) { mutableStateOf(target.notes) }
        AlertDialog(
            onDismissRequest = { editingCheckpoint = null },
            title = { Text("Edit Checkpoint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = editNotes, onValueChange = { editNotes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (InputValidator.validateTitleOrDescription(editName, "Checkpoint name").isValid) {
                        onUpdateCheckpoint(target.id, editName.trim(), editNotes.trim())
                        editingCheckpoint = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingCheckpoint = null }) { Text("Cancel") }
            }
        )
    }
}
