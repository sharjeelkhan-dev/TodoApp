package com.todoapp

import com.todoapp.data.local.entity.TaskEntity
import com.todoapp.data.mapper.toDomainModel
import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import com.todoapp.domain.model.TaskPriority
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Unit tests for TaskEntity - the Room database entity.
 */
@DisplayName("TaskEntity Unit Tests")
class TaskEntityUnitTest {

    private lateinit var entity: TaskEntity
    private lateinit var domainTask: Task

    @BeforeEach
    fun setUp() {
        val now = 1_705_300_000_000L

        entity = TaskEntity(
            id = "1",
            title = "Test Task",
            description = "A test task description",
            category = "WORK",
            priority = "HIGH",
            isCompleted = false,
            userId = "test_user",
            createdAt = now,
            updatedAt = now,
            syncStatus = 0,
            dueDate = null,
            dueTime = null,
            aiPriorityScore = null
        )

        domainTask = entity.toDomainModel()
    }

    @Test
    @DisplayName("Entity should convert to domain model correctly")
    fun `entity to domain model conversion`() {
        assertEquals("1", domainTask.id)
        assertEquals("Test Task", domainTask.title)
        assertEquals("A test task description", domainTask.description)
        assertEquals(TaskCategory.WORK, domainTask.category)
        assertEquals(TaskPriority.HIGH, domainTask.priority)
        assertFalse(domainTask.isCompleted)
        assertEquals("test_user", domainTask.userId)
        assertTrue(domainTask.isSynced)
        assertTrue(domainTask.subTasks.isEmpty())
    }

    @Test
    @DisplayName("Entity should have correct default values")
    fun `entity default values`() {
        assertEquals(0, entity.syncStatus)
        assertFalse(entity.isCompleted)
        assertNull(entity.dueDate)
        assertNull(entity.dueTime)
        assertNull(entity.aiPriorityScore)
    }

    @Test
    @DisplayName("Entity should preserve all fields")
    fun `entity preserves all fields`() {
        assertEquals("1", entity.id)
        assertEquals("Test Task", entity.title)
        assertEquals("A test task description", entity.description)
        assertEquals("WORK", entity.category)
        assertEquals("HIGH", entity.priority)
        assertEquals("test_user", entity.userId)
        assertEquals(entity.createdAt, entity.updatedAt)
    }
}