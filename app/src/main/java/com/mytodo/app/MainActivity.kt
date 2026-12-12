package com.mytodo.app

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import org.json.JSONArray
import org.json.JSONObject

data class Task(val id: Long, val title: String, val done: Boolean = false)

class TodoViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("todo", Context.MODE_PRIVATE)
    val tasks: SnapshotStateList<Task> = mutableStateListOf()

    init {
        val arr = JSONArray(prefs.getString("tasks", "[]") ?: "[]")
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            tasks.add(Task(o.getLong("id"), o.getString("title"), o.getBoolean("done")))
        }
    }

    private fun save() {
        val arr = JSONArray()
        tasks.forEach { arr.put(JSONObject().put("id", it.id).put("title", it.title).put("done", it.done)) }
        prefs.edit().putString("tasks", arr.toString()).apply()
    }

    fun add(title: String) {
        val t = title.trim()
        if (t.isEmpty()) return
        tasks.add(0, Task(System.currentTimeMillis(), t)); save()
    }
    fun toggle(id: Long) {
        val i = tasks.indexOfFirst { it.id == id }
        if (i >= 0) { tasks[i] = tasks[i].copy(done = !tasks[i].done); save() }
    }
    fun edit(id: Long, title: String) {
        val i = tasks.indexOfFirst { it.id == id }
        if (i >= 0 && title.isNotBlank()) { tasks[i] = tasks[i].copy(title = title.trim()); save() }
    }
    fun delete(id: Long) { tasks.removeAll { it.id == id }; save() }
    fun clearDone() { tasks.removeAll { it.done }; save() }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                TodoScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(vm: TodoViewModel = viewModel()) {
    var filter by remember { mutableIntStateOf(0) } // 0 All, 1 Active, 2 Done
    var input by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Task?>(null) }
    val labels = listOf("All", "Active", "Done")
    val shown = vm.tasks.filter { filter == 0 || (filter == 1 && !it.done) || (filter == 2 && it.done) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Todo") },
                actions = {
                    TextButton(onClick = { vm.clearDone() }) { Text("Clear done") }
                }
            )
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    modifier = Modifier.weight(1f), singleLine = true,
                    placeholder = { Text("New task...") }
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = { vm.add(input); input = "" }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEachIndexed { i, l ->
                    FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(l) })
                }
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tasks here", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(shown, key = { it.id }) { t ->
                        Row(
                            Modifier.fillMaxWidth().clickable { editing = t }.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = t.done, onCheckedChange = { vm.toggle(t.id) })
                            Text(
                                t.title, Modifier.weight(1f),
                                textDecoration = if (t.done) TextDecoration.LineThrough else null,
                                color = if (t.done) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { vm.delete(t.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { t ->
        var text by remember(t.id) { mutableStateOf(t.title) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit task") },
            text = { OutlinedTextField(value = text, onValueChange = { text = it }) },
            confirmButton = { TextButton(onClick = { vm.edit(t.id, text); editing = null }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}
