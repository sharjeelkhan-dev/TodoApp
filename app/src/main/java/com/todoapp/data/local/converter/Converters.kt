package com.todoapp.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.todoapp.data.local.entity.TaskEntity
import com.todoapp.domain.model.SubTask
import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import com.todoapp.domain.model.TaskPriority
import java.util.Date

private val gson = Gson()
private val subTaskType = object : TypeToken<List<SubTask>>() {}.type

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromSubTaskList(value: List<SubTask>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toSubTaskList(value: String?): List<SubTask>? {
        return try {
            if (value == null) null else gson.fromJson(value, subTaskType)
        } catch (_: Exception) {
            null
        }
    }

    /** Convert TaskEntity to domain Task model */
    fun TaskEntity.toDomainModel(): Task {
        return Task(
            id = id,
            title = title,
            description = description.orEmpty(),
            category = TaskCategory.valueOf(category),
            priority = TaskPriority.valueOf(priority),
            isCompleted = isCompleted,
            isReminderEnabled = isReminderEnabled,
            dueDate = fromTimestamp(dueDate),
            dueTime = dueTime,
            createdAt = fromTimestamp(createdAt) ?: Date(createdAt),
            updatedAt = fromTimestamp(updatedAt) ?: Date(updatedAt),
            userId = userId,
            isSynced = syncStatus != 0,
            aiPriorityScore = aiPriorityScore,
            subTasks = toSubTaskList(subTasks) ?: emptyList()
        )
    }

    /** Convert domain Task model to TaskEntity */
    fun fromDomainModel(task: Task): TaskEntity {
        return TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            category = task.category.name,
            priority = task.priority.name,
            isCompleted = task.isCompleted,
            isReminderEnabled = task.isReminderEnabled,
            dueDate = task.dueDate?.time,
            dueTime = task.dueTime,
            createdAt = task.createdAt.time,
            updatedAt = task.updatedAt.time,
            userId = task.userId,
            syncStatus = if (task.isSynced) 1 else 0,
            aiPriorityScore = task.aiPriorityScore,
            subTasks = fromSubTaskList(task.subTasks) ?: "[]"
        )
    }
}