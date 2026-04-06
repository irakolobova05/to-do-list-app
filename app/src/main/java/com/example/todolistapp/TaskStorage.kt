package com.example.todolistapp

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore by preferencesDataStore("tasks")

object TaskStorage {
    private val TASKS_KEY = stringPreferencesKey("tasks")

    suspend fun saveTasks(context: Context, tasks: List<TaskItem>) {
        val json = Json.encodeToString(tasks)
        context.dataStore.edit {
            it[TASKS_KEY] = json
        }
    }

    suspend fun loadTasks(context: Context): List<TaskItem> {
        val prefs = context.dataStore.data.first()
        val json = prefs[TASKS_KEY] ?: return emptyList()
        return Json.decodeFromString(json)
    }
}