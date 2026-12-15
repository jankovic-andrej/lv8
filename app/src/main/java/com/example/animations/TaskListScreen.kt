package com.example.animations

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.animations.ui.theme.taskColors

@Preview(showBackground = true)
@Composable
fun TaskListScreen(
    onTaskClick: (Task) -> Unit = {},
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    val tasks = remember { allTasks.toMutableStateList() }
    val focusManager = LocalFocusManager.current

    val visibleTasks = tasks.filter { it.title.contains(query, ignoreCase = true) }
    val doneCount = tasks.count { it.isDone.value }
    val remaining = tasks.size - doneCount
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.tasklist),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "My Tasks",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            // TODO 7b: Dodati TextButton za promjenu teme aplikacije.
            TextButton(onClick = onToggleTheme) {
                Text(if (darkTheme) "Light" else "Dark")
            }
        }

        TaskSummaryHeader(title = "Today", remaining = remaining, progress = progress)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search tasks") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (visibleTasks.isEmpty()) {
            Text("No matching tasks")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(visibleTasks, key = { it.id }) { task ->
                TaskItem(
                    task = task,
                    onClick = {
                        focusManager.clearFocus()
                        onTaskClick(task)
                    },
                    // TODO 5: Animirati pojavu, nestajanje i promjenu mjesta pojedinog zadatka prilikom pretrage.
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                )
            }
        }
    }
}

@Composable
fun TaskSummaryHeader(title: String, remaining: Int, progress: Float) {
    // TODO 2: animirati progress bar value.
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        label = "progressAnimation"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.taskColors.summaryHeaderBackground
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            // TODO 3: Animirati promjenu broja preostalih zadataka.
            Row {
                AnimatedContent(
                    targetState = remaining,
                    label = "remainingAnimation"
                ) { count ->
                    Text(text = "$count")
                }
                Text(text = " tasks left")
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun TaskItem(task: Task, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    val isDone = task.isDone.value
    val colors = MaterialTheme.taskColors
    // TODO 1: Implementirati animaciju između dvije pozadinske boje kada se isDone promjeni.
    val backgroundColor by animateColorAsState(
        targetValue = if (isDone) colors.completedTaskBackground else colors.taskBackground,
        label = "backgroundColorAnimation"
    )

    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = isDone, onCheckedChange = { task.isDone.value = it })
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(text = "Due: ${task.dueDate}")
                // TODO 4: Implementirati AnimatedVisibility
                AnimatedVisibility(
                    visible = isDone,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = "Completed",
                        color = colors.completedLabel,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskItemPreview() {
    TaskItem(
        task = Task(1, "Buy groceries", "Tomorrow"),
        modifier = Modifier.fillMaxWidth()
    )
}