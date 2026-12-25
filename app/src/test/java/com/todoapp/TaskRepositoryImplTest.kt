package com.todoapp

import com.todoapp.data.local.dao.TaskDao
import com.todoapp.data.local.entity.TaskEntity
import com.todoapp.data.remote.FirestoreDataSource
import com.todoapp.data.repository.TaskRepositoryImpl
import com.todoapp.domain.model.FilterOption
import com.todoapp.domain.model.SortOrder
import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("TaskRepositoryImpl Unit Tests")
class TaskRepositoryImplTest {

    private lateinit var repository: TaskRepositoryImpl
    private lateinit var mockTaskDao: TaskDao
    private lateinit var mockFirestoreDataSource: FirestoreDataSource

    private val now = 1_705_300_000_000L

    @BeforeEach
    fun setUp() {
        mockTaskDao = mockk(relaxed = true)
        mockFirestoreDataSource = mockk(relaxed = true)

        repository = TaskRepositoryImpl(
            taskDao = mockTaskDao,
            firestoreDataSource = mockFirestoreDataSource
        )
    }

    private fun sampleEntity(
        id: String = "1",
        title: String = "Task 1",
        description: String = "Desc 1",
        category: String = "WORK",
        priority: String = "HIGH",
        isCompleted: Boolean = false,
        userId: String = "user1",
        syncStatus: Int = 0,
        aiPriorityScore: Int? = null
    ) = TaskEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        priority = priority,
        isCompleted = isCompleted,
        userId = userId,
        createdAt = now,
        updatedAt = now,
        syncStatus = syncStatus,
        dueDate = null,
        dueTime = null,
        aiPriorityScore = aiPriorityScore
    )

    @Test
    @DisplayName("getTasks should return all tasks when no filter applied")
    fun `getTasks with no filter returns all tasks`() = runTest {
        val testTasks = listOf(
            sampleEntity(id = "1", title = "Task 1", isCompleted = false),
            sampleEntity(id = "2", title = "Task 2", category = "PERSONAL", priority = "MEDIUM", isCompleted = true)
        )

        every { mockTaskDao.getAllTasks() } returns flowOf(testTasks)

        val result = repository.getTasks(FilterOption())
        assertNotNull(result)

        val collected = awaitFlow(result)
        assertEquals(2, collected.size)
    }

    @Test
    @DisplayName("getTasks should filter by category")
    fun `getTasks filters by category`() = runTest {
        val testTasks = listOf(sampleEntity(id = "1", title = "Work Task", category = "WORK"))
        every { mockTaskDao.getAllTasks() } returns flowOf(testTasks)

        val result = repository.getTasks(FilterOption(category = TaskCategory.WORK))
        val collected = awaitFlow(result)

        assertEquals(1, collected.size)
        assertEquals("WORK", collected[0].category.name)
    }

    @Test
    @DisplayName("getTasks should filter by priority")
    fun `getTasks filters by priority high first`() = runTest {
        val tasks = listOf(
            sampleEntity(id = "1", title = "High Priority", category = "WORK", priority = "HIGH", isCompleted = false, aiPriorityScore = 90),
            sampleEntity(id = "2", title = "Low Priority", category = "PERSONAL", priority = "LOW", isCompleted = false, aiPriorityScore = 10)
        )
        every { mockTaskDao.getTasksByPriorityHighFirst() } returns flowOf(tasks)

        val result = repository.getTasks(FilterOption(sortOrder = SortOrder.PRIORITY_HIGH_FIRST))
        val emissions = result.toList()

        verify(exactly = 1) { mockTaskDao.getTasksByPriorityHighFirst() }

        val collected = emissions.flatten()
        assertEquals(2, collected.size, "Emissions were: $emissions")
        assertEquals(listOf("HIGH", "LOW"), collected.map { it.priority.name })
    }

    @Test
    @DisplayName("getTaskById should return task by ID")
    fun `getTaskById returns task`() = runTest {
        val testTask = sampleEntity(id = "1", title = "Specific Task", priority = "MEDIUM")
        every { mockTaskDao.getTaskById("1") } returns flowOf(testTask)

        val collected = repository.getTaskById("1").toList().firstOrNull()

        assertEquals("1", collected?.id)
        assertEquals("Specific Task", collected?.title)
    }

    @Test
    @DisplayName("getTaskById should return null for non-existent task")
    fun `getTaskById returns null for non-existent`() = runTest {
        every { mockTaskDao.getTaskById("999") } returns flowOf(null)

        val collected = repository.getTaskById("999").toList().firstOrNull()

        assertNull(collected)
    }

    @Test
    @DisplayName("searchTasks should search by query")
    fun `searchTasks searches by query`() = runTest {
        val searchResults = listOf(
            sampleEntity(id = "1", title = "Buy groceries", description = "Weekly shopping", category = "PERSONAL", priority = "MEDIUM")
        )
        every { mockTaskDao.searchTasks("groceries") } returns flowOf(searchResults)

        val collected = awaitFlow(repository.searchTasks("groceries"))

        assertEquals(1, collected.size)
        assertEquals("Buy groceries", collected[0].title)
    }

    @Test
    @DisplayName("upsertTask should insert new task")
    fun `upsertTask inserts new task`() = runTest {
        val newTask = Task(title = "New Task", description = "A new task")

        repository.upsertTask(newTask)

        coVerify(exactly = 1) { mockTaskDao.upsertTask(any()) }
    }

    @Test
    @DisplayName("upsertTask should use existing ID when present")
    fun `upsertTask uses existing ID`() = runTest {
        val existingTask = Task(id = "existing_123", title = "Existing Task")

        repository.upsertTask(existingTask)

        coVerify(exactly = 1) { mockTaskDao.upsertTask(any()) }
    }

    @Test
    @DisplayName("deleteTask should soft delete the task")
    fun `deleteTask soft deletes task`() = runTest {
        val taskToDelete = Task(id = "1", title = "Task to delete")

        repository.deleteTask(taskToDelete)

        coVerify { mockTaskDao.softDeleteTask("1", any()) }
    }

    @Test
    @DisplayName("toggleCompletion should toggle the completion status")
    fun `toggleCompletion toggles status`() = runTest {
        repository.toggleCompletion("1")

        coVerify { mockTaskDao.toggleCompletion("1", any()) }
    }

    @Test
    @DisplayName("syncToCloud should upload pending tasks")
    fun `syncToCloud uploads pending tasks`() = runTest {
        val pendingTask = sampleEntity(id = "1", title = "Pending Task", syncStatus = 1)

        coEvery { mockTaskDao.getPendingUploadTasks() } returns listOf(pendingTask)
        coEvery { mockFirestoreDataSource.uploadTask(any(), any()) } just Runs

        repository.syncToCloud()

        coVerify { mockTaskDao.getPendingUploadTasks() }
        coVerify(exactly = 1) { mockFirestoreDataSource.uploadTask(any(), any()) }
    }

    @Test
    @DisplayName("syncFromCloud should sync tasks from cloud")
    fun `syncFromCloud syncs tasks`() = runTest {
        val remoteTasks = listOf(sampleEntity(id = "1", title = "Remote Task", priority = "MEDIUM"))

        coEvery { mockFirestoreDataSource.fetchAllTasks("user1") } returns remoteTasks

        repository.syncFromCloud("user1")

        coVerify { mockFirestoreDataSource.fetchAllTasks("user1") }
    }

    @Test
    @DisplayName("backupTasks should backup all tasks")
    fun `backupTasks backs up tasks`() = runTest {
        val tasksToBackup = listOf(sampleEntity(id = "1", title = "Backup Task", userId = ""))

        coEvery { mockTaskDao.getAllTasksForBackup() } returns tasksToBackup
        coEvery { mockFirestoreDataSource.backupTasks(any(), any()) } just Runs

        repository.backupTasks("user1")

        coVerify { mockTaskDao.getAllTasksForBackup() }
        coVerify(exactly = 1) {
            mockFirestoreDataSource.backupTasks(
                eq("user1"),
                match { it.size == 1 && it.first().id == "1" }
            )
        }
    }

    @Test
    @DisplayName("restoreTasks should restore tasks from backup")
    fun `restoreTasks restores tasks`() = runTest {
        val restoredTasks = listOf(sampleEntity(id = "1", title = "Restored Task"))

        coEvery { mockFirestoreDataSource.restoreTasks("user1") } returns restoredTasks

        repository.restoreTasks("user1")

        coVerify { mockFirestoreDataSource.restoreTasks("user1") }
    }

    private suspend fun <T> awaitFlow(flow: Flow<List<T>>): List<T> {
        return flow.toList().flatten()
    }
}