package com.todoapp

import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import com.todoapp.domain.model.TaskPriority
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.Date
import java.util.UUID

@DisplayName("Task Model Unit Tests")
class TaskUnitTest {
    private lateinit var task: Task
    private val testId: String = UUID.randomUUID().toString()

    @BeforeEach
    fun setUp() {
        task = Task(
            id = testId,
            title = "Test Task",
            description = "A test task description",
            category = TaskCategory.WORK,
            priority = TaskPriority.HIGH,
            isCompleted = false,
            isReminderEnabled = true,
            dueDate = Date(),
            dueTime = "09:00",
            userId = "test_user_123"
        )
    }

    @Test
    @DisplayName("Task should be created with correct default values")
    fun testTaskDefaultValues() {
        assert(task.id == testId)
        assert(task.title == "Test Task")
        assert(task.description == "A test task description")
        assert(task.category == TaskCategory.WORK)
        assert(task.priority == TaskPriority.HIGH)
        assert(!task.isCompleted)
        assert(task.isReminderEnabled)
        assert(task.userId == "test_user_123")
        assert(task.subTasks.isEmpty())
        assert(task.aiPriorityScore == null)
    }

    @Test
    @DisplayName("Task should allow modification of properties")
    fun testTaskModification() {
        val updatedTask = task.copy(
            title = "Updated Task",
            isCompleted = true
        )

        assert(updatedTask.title == "Updated Task")
        assert(updatedTask.isCompleted)
        assert(updatedTask.id == task.id)
        assert(updatedTask.description == task.description)
    }

    @Test
    @DisplayName("Task should preserve blank ID when explicitly passed")
    fun testTaskBlankId() {
        val taskWithBlankId = Task(id = "", title = "New Task")
        assert(taskWithBlankId.id.isEmpty())
        assert(taskWithBlankId.title == "New Task")
    }

    @Test
    @DisplayName("Task equality should work correctly")
    fun testTaskEquality() {
        val task1 = Task(title = "Same Task")
        val task2 = Task(title = "Same Task")

        assert(task1 == task2)
    }

    @Test
    @DisplayName("Task should have correct due date handling")
    fun testDueDateHandling() {
        val taskWithDueDate = Task(
            title = "Due Task",
            dueDate = Date()
        )
        assert(taskWithDueDate.dueDate != null)
        assert(taskWithDueDate.dueTime == null)

        val taskWithoutDueDate = Task(title = "No Due Date")
        assert(taskWithoutDueDate.dueDate == null)
    }
}