package com.example.todolistapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolistapp.Task
import com.example.todolistapp.ui.theme.Montserrat
import com.example.todolistapp.ui.theme.TodoListAppTheme
import com.example.todolistapp.ui.theme.buttonColor
import com.example.todolistapp.ui.theme.color1
import com.example.todolistapp.ui.theme.color2
import com.example.todolistapp.ui.theme.textColor
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.nio.file.WatchEvent
@Serializable
data class TaskItem(
    val name: String,
    var isDone: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Scaffold(
                content = { innerPadding: PaddingValues ->
                    val context = LocalContext.current
                    val scope = rememberCoroutineScope()
                    val tasks = remember {
                        mutableStateListOf<TaskItem>()
                    }
                    var isLoading by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        val saved = TaskStorage.loadTasks(context)
                        tasks.addAll(saved)
                        isLoading = false
                    }
                    fun save() {
                        scope.launch {
                            TaskStorage.saveTasks(context, tasks)
                        }
                    }
                    val focusManager = LocalFocusManager.current

                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .background(Color.White)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                focusManager.clearFocus()
                            }
                    ) {

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            item {
                                Spacer(Modifier.height(40.dp))
                                AppHeader()
                                Spacer(Modifier.height(10.dp))
                            }

                            itemsIndexed(tasks) { index, task ->
                                Task(
                                    task = task,
                                    onCheckedChange = { isChecked ->
                                        tasks[index] = task.copy(isDone = isChecked)
                                        save()
                                    },
                                    onDelete = {
                                        tasks.removeAt(index)
                                        save()
                                    },
                                    onNameChange = { newName ->
                                        tasks[index] = task.copy(name = newName)
                                        save()
                                    }
                                )
                            }

                            if (!isLoading && tasks.isEmpty()) {
                                item {
                                    Text(
                                        text = "Задач пока нет",
                                        fontFamily = Montserrat,
                                        fontSize = 16.sp,
                                        color = textColor,
                                        modifier = Modifier.padding(top = 32.dp)
                                    )
                                }
                            }
                            else if (isLoading) {
                                item {
                                    Text(
                                        text = "Загрузка...",
                                        fontFamily = Montserrat,
                                        fontSize = 16.sp,
                                        color = textColor,
                                        modifier = Modifier.padding(top = 32.dp)
                                    )
                                }
                            }

                        }

                        AddButton(
                            onAddTask = {
                                tasks.add(TaskItem("Новая задача"))
                                save()
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 32.dp, bottom = 60.dp)
                        )
                    }
                }
            )

        }
    }
}



@Composable
fun AppHeader(){
    Column {
        Text(
            text = "Список задач",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp
        )

    }
}
@Composable
fun Task(
    task: TaskItem,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onNameChange: (String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var text by remember(task.name) { mutableStateOf(task.name) }
    val backgroundColor = if (task.isDone) color2 else color1

    Row(
        modifier = Modifier
            .padding(top = 16.dp)
            .background(backgroundColor, shape = RoundedCornerShape(16.dp))
            .width(300.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = task.isDone,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = textColor,
                uncheckedColor = Color.Gray,
                checkmarkColor = Color.White )
        )

        Spacer(modifier = Modifier.width(8.dp))

        if (isEditing) {
            var hasFocus by remember { mutableStateOf(false) }

            TextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState ->
                        if (hasFocus && !focusState.isFocused) {
                            onNameChange(text)
                            isEditing = false
                        }
                        hasFocus = focusState.isFocused
                    },
                textStyle = TextStyle(color = textColor, fontFamily = Montserrat),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        onNameChange(text)
                        isEditing = false
                    }
                )
            )

        } else {
            Text(
                text = task.name,
                fontFamily = Montserrat,
                fontSize = 16.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        isEditing = true
                    }
            )
        }

        IconButton(
            onClick = {
                if (isEditing) {
                    onNameChange(text)
                    isEditing = false
                } else {
                    onDelete()
                }
            }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.delete_button),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AddButton(
    onAddTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onAddTask,
        modifier = modifier
            .width(64.dp)
            .height(64.dp),
        shape = RoundedCornerShape(1000.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor
        )
    ) {
        Text(
            text = "+",
            fontFamily = Montserrat,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
@Preview(showBackground = true, showSystemUi = true)
private fun AppHeaderPreview() {
    AppHeader()
}

@Composable
@Preview(showBackground = true)
private fun TaskPreview() {
    val task = TaskItem("")
    Task(task, {},{},{})
}

@Composable
@Preview(showBackground = true)
private fun AddButtonPreview() {
    AddButton({})
}