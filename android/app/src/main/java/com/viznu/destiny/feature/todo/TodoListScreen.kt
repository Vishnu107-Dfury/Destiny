package com.viznu.destiny.feature.todo

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class TodoTask(
    val id: String,
    val title: String,
    val deadline: String,
    val tripName: String,
    val isCompleted: Boolean = false
)

@Composable
fun TodoListScreen(
    activeTripName: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tasks = remember {
        mutableStateListOf<TodoTask>().apply {
            addAll(loadTasks(context, activeTripName))
        }
    }

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoTask?>(null) }
    var titleInput by remember { mutableStateOf("") }
    var deadlineInput by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("All") }

    fun persist() {
        saveTasks(context, tasks)
        val uid = Firebase.auth.currentUser?.uid
        if (uid != null) {
            scope.launch {
                runCatching {
                    Firebase.firestore.collection("users").document(uid)
                        .collection("todoTasks").document("list")
                        .set(mapOf("items" to tasks.map {
                            mapOf(
                                "id" to it.id,
                                "title" to it.title,
                                "deadline" to it.deadline,
                                "tripName" to it.tripName,
                                "isCompleted" to it.isCompleted
                            )
                        }))
                }
            }
        }
    }

    val filtered = when (filterMode) {
        "Pending" -> tasks.filter { !it.isCompleted }
        "Completed" -> tasks.filter { it.isCompleted }
        else -> tasks.toList()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFF09090B),
        topBar = {
            DestinyTopAppBar(
                title = "Trip To-Do List",
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    titleInput = ""
                    deadlineInput = ""
                    showEditorDialog = true
                },
                containerColor = Color(0xFFA78BFA),
                contentColor = Color(0xFF0A0012)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Pending", "Completed").forEach { tab ->
                    val selected = tab == filterMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color(0xFFA78BFA).copy(alpha = 0.22f) else Color(0xFF121217))
                            .border(1.dp, if (selected) Color(0xFFA78BFA) else Color(0xFF27272A), RoundedCornerShape(999.dp))
                            .clickable { filterMode = tab }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA)
                        )
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { task ->
                    DestinyCard(
                        backgroundColor = Color(0xFF121217),
                        borderColor = if (task.isCompleted) Color(0xFF34D399).copy(alpha = 0.35f) else Color(0xFF27272A)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        val idx = tasks.indexOfFirst { it.id == task.id }
                                        if (idx >= 0) {
                                            tasks[idx] = task.copy(isCompleted = !task.isCompleted)
                                            persist()
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Toggle",
                                    tint = if (task.isCompleted) Color(0xFF34D399) else Color(0xFFA78BFA),
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (task.isCompleted) Color(0xFF71717A) else Color(0xFFFAFAFA)
                                    )
                                    val sub = listOfNotNull(
                                        task.tripName.takeIf { it.isNotBlank() },
                                        task.deadline.takeIf { it.isNotBlank() }?.let { "Due: $it" }
                                    ).joinToString(" • ")
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = Color(0xFFA1A1AA)
                                        )
                                    }
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        editingTask = task
                                        titleInput = task.title
                                        deadlineInput = task.deadline
                                        showEditorDialog = true
                                    }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFFA1A1AA), modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        tasks.removeAll { it.id == task.id }
                                        persist()
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showEditorDialog) {
        AlertDialog(
            onDismissRequest = { showEditorDialog = false },
            containerColor = Color(0xFF121217),
            title = {
                Text(
                    text = if (editingTask == null) "Add Trip Task" else "Edit Task",
                    color = Color(0xFFFAFAFA),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Task (e.g. Book train tickets)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = deadlineInput,
                        onValueChange = { deadlineInput = it },
                        label = { Text("Deadline / Reminder (e.g. Tomorrow 6 PM)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (titleInput.isNotBlank()) {
                            val existing = editingTask
                            if (existing == null) {
                                tasks.add(
                                    0,
                                    TodoTask(
                                        id = "todo_${System.currentTimeMillis()}",
                                        title = titleInput.trim(),
                                        deadline = deadlineInput.trim(),
                                        tripName = activeTripName
                                    )
                                )
                            } else {
                                val idx = tasks.indexOfFirst { it.id == existing.id }
                                if (idx >= 0) {
                                    tasks[idx] = existing.copy(
                                        title = titleInput.trim(),
                                        deadline = deadlineInput.trim()
                                    )
                                }
                            }
                            persist()
                            showEditorDialog = false
                        }
                    }
                ) {
                    Text("Save", color = Color(0xFFA78BFA), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditorDialog = false }) {
                    Text("Cancel", color = Color(0xFFA1A1AA))
                }
            }
        )
    }
}

private fun loadTasks(context: Context, tripName: String): List<TodoTask> {
    val prefs = context.getSharedPreferences("destiny_todo_prefs", Context.MODE_PRIVATE)
    val raw = prefs.getString("tasks_json", null)
    if (raw.isNullOrBlank()) {
        return listOf(
            TodoTask("t1", "Book train / bus tickets", "Before departure", tripName, false),
            TodoTask("t2", "Pack clothes & essentials", "1 day before", tripName, false),
            TodoTask("t3", "Carry government ID proof", "Day of travel", tripName, false),
            TodoTask("t4", "Charge mobile phone & power bank", "Night before", tripName, false)
        )
    }
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            TodoTask(
                id = o.optString("id"),
                title = o.optString("title"),
                deadline = o.optString("deadline"),
                tripName = o.optString("tripName", tripName),
                isCompleted = o.optBoolean("isCompleted", false)
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveTasks(context: Context, list: List<TodoTask>) {
    val arr = JSONArray()
    list.forEach { t ->
        arr.put(
            JSONObject()
                .put("id", t.id)
                .put("title", t.title)
                .put("deadline", t.deadline)
                .put("tripName", t.tripName)
                .put("isCompleted", t.isCompleted)
        )
    }
    context.getSharedPreferences("destiny_todo_prefs", Context.MODE_PRIVATE)
        .edit()
        .putString("tasks_json", arr.toString())
        .apply()
}
