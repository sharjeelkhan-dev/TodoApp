package com.todoapp

import com.todoapp.data.local.entity.TaskEntity
import com.todoapp.data.mapper.toDomainModel
import com.todoapp.data.mapper.toEntity
import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import com.todoapp.domain.model.TaskPriority
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("Converters Unit Tests")
class ConvertersUnitTest {

    private lateinit var taskEntity: TaskEntity
    private lateinit var taskDomain: Task

    @BeforeEach
    fun setUp() {
        val now = 1_705_300_000_000L

        taskEntity = TaskEntity(
            id = "1",
            title = "Test Task",
            description = "A detailed description",
            category = "WORK",
            priority = "HIGH",
            isCompleted = true,
            userId = "user_123",
            createdAt = now,
            updatedAt = now,
            syncStatus = 1,
            dueDate = now,
            dueTime = "09:30",
            aiPriorityScore = 85
        )
        taskDomain = taskEntity.toDomainModel()
    }

    @Test
    @DisplayName("Entity should convert to domain model with expected fields")
    fun `convert entity to domain - fields`() {
        assertEquals("Test Task", taskDomain.title)
        assertEquals("A detailed description", taskDomain.description)
        assertEquals(TaskCategory.WORK, taskDomain.category)
        assertEquals(TaskPriority.HIGH, taskDomain.priority)
        assertTrue(taskDomain.isCompleted)
        assertEquals("user_123", taskDomain.userId)
        assertEquals(85, taskDomain.aiPriorityScore)
        assertNotNull(taskDomain.dueDate)
        assertEquals("09:30", taskDomain.dueTime)
        assertTrue(taskDomain.subTasks.isEmpty())
    }

    @Test
    @DisplayName("Domain model should convert back to entity correctly")
    fun `domain model to entity round-trip`() {
        val entityBack = taskDomain.toEntity()
        assertEquals(taskEntity.id, entityBack.id)
        assertEquals(taskDomain.title, entityBack.title)
        assertEquals(taskDomain.description, entityBack.description)
        assertEquals(taskDomain.category.name, entityBack.category)
        assertEquals(taskDomain.priority.name, entityBack.priority)
        assertEquals(taskDomain.isCompleted, entityBack.isCompleted)
        assertEquals(taskDomain.userId, entityBack.userId)

        val expectedSyncStatus = if (taskDomain.isSynced) 0 else 1
        assertEquals(expectedSyncStatus, entityBack.syncStatus)
    }

    @Test
    @DisplayName("Entity should handle null fields gracefully")
    fun `entity handles null fields`() {
        val entityWithNulls = TaskEntity(
            id = "2",
            title = "Task with nulls",
            description = null,
            category = "PERSONAL",
            priority = "LOW",
            isCompleted = false,
            userId = "",
            createdAt = 1_705_300_000_000L,
            updatedAt = 1_705_300_000_000L,
            syncStatus = 0,
            dueDate = null,
            dueTime = null,
            aiPriorityScore = null
        )
        val domainFromNulls = entityWithNulls.toDomainModel()
        assertEquals("Task with nulls", domainFromNulls.title)
        assertEquals("", domainFromNulls.description)
        assertEquals(TaskCategory.PERSONAL, domainFromNulls.category)
        assertEquals(TaskPriority.LOW, domainFromNulls.priority)
        assertFalse(domainFromNulls.isCompleted)
        assertNull(domainFromNulls.aiPriorityScore)
        assertNull(domainFromNulls.dueDate)
        assertNull(domainFromNulls.dueTime)
    }
}