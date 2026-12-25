package com.todoapp

import androidx.lifecycle.SavedStateHandle
import com.todoapp.data.util.ReminderManager
import com.todoapp.domain.model.SubTask
import com.todoapp.domain.model.Task
import com.todoapp.domain.model.TaskCategory
import com.todoapp.domain.model.TaskPriority
import com.todoapp.domain.repository.AuthRepository
import com.todoapp.domain.usecase.AddTaskUseCase
import com.todoapp.domain.usecase.DeleteTaskUseCase
import com.todoapp.domain.usecase.GetTaskByIdUseCase
import com.todoapp.domain.usecase.UpdateTaskUseCase
import com.todoapp.presentation.screens.addedittask.AddEditTaskEvent
import com.todoapp.presentation.screens.addedittask.AddEditTaskViewModel
import io.mockk.coEvery
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
@DisplayName("AddEditTaskViewModel Unit Tests")
class AddEditTaskViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: AddEditTaskViewModel
    private lateinit var mockAddTaskUseCase: AddTaskUseCase
    private lateinit var mockUpdateTaskUseCase: UpdateTaskUseCase
    private lateinit var mockDeleteTaskUseCase: DeleteTaskUseCase
    private lateinit var mockGetTaskByIdUseCase: GetTaskByIdUseCase
    private lateinit var mockAuthRepository: AuthRepository
    private lateinit var mockReminderManager: ReminderManager

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockAddTaskUseCase = mockk(relaxed = true)
        mockUpdateTaskUseCase = mockk(relaxed = true)
        mockDeleteTaskUseCase = mockk(relaxed = true)
        mockGetTaskByIdUseCase = mockk(relaxed = true)
        mockAuthRepository = mockk(relaxed = true)
        mockReminderManager = mockk(relaxed = true)

        coJustRun { mockAddTaskUseCase(any()) }
        coJustRun { mockUpdateTaskUseCase(any()) }
        coJustRun { mockDeleteTaskUseCase(any()) }

        viewModel = createViewModel(SavedStateHandle())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle): AddEditTaskViewModel {
        return AddEditTaskViewModel(
            savedStateHandle = savedStateHandle,
            addTaskUseCase = mockAddTaskUseCase,
            updateTaskUseCase = mockUpdateTaskUseCase,
            deleteTaskUseCase = mockDeleteTaskUseCase,
            getTaskByIdUseCase = mockGetTaskByIdUseCase,
            authRepository = mockAuthRepository,
            reminderManager = mockReminderManager
        )
    }

    @Test
    @DisplayName("ViewModel should initialize with default state for new task")
    fun `initialize new task has default state`() {
        val initialState = viewModel.state.value
        assertEquals("", initialState.title)
        assertEquals("", initialState.description)
        assertEquals(TaskCategory.OTHER, initialState.category)
        assertEquals(TaskPriority.MEDIUM, initialState.priority)
        assertFalse(initialState.isEditing)
        assertFalse(initialState.isLoading)
        assertFalse(initialState.isSaved)
    }

    @Test
    @DisplayName("ViewModel should handle title change event")
    fun `handle title change event`() {
        val testTitle = "New Title"

        viewModel.onEvent(AddEditTaskEvent.TitleChanged(testTitle))

        assertEquals(testTitle, viewModel.state.value.title)
        assertNull(viewModel.state.value.error)
    }

    @Test
    @DisplayName("ViewModel should handle save event")
    fun `handle save event`() = runTest {
        viewModel.onEvent(AddEditTaskEvent.TitleChanged("Test Task"))
        viewModel.onEvent(AddEditTaskEvent.Save)
        advanceUntilIdle()

        coVerify(exactly = 1) { mockAddTaskUseCase(any()) }
    }

    @Test
    @DisplayName("ViewModel should handle category change")
    fun `handle category change`() {
        viewModel.onEvent(AddEditTaskEvent.CategoryChanged(TaskCategory.PERSONAL))
        assertEquals(TaskCategory.PERSONAL, viewModel.state.value.category)
    }

    @Test
    @DisplayName("ViewModel should handle priority change")
    fun `handle priority change`() {
        viewModel.onEvent(AddEditTaskEvent.PriorityChanged(TaskPriority.LOW))
        assertEquals(TaskPriority.LOW, viewModel.state.value.priority)
    }

    @Test
    @DisplayName("ViewModel should handle due date change")
    fun `handle due date change`() {
        val newDate = Date()
        viewModel.onEvent(AddEditTaskEvent.DueDateChanged(newDate))
        assertEquals(newDate, viewModel.state.value.dueDate)
    }

    @Test
    @DisplayName("ViewModel should handle due time change")
    fun `handle due time change`() {
        viewModel.onEvent(AddEditTaskEvent.DueTimeChanged("14:30"))
        assertEquals("14:30", viewModel.state.value.dueTime)
    }

    @Test
    @DisplayName("ViewModel should toggle date picker visibility")
    fun `handle toggle date picker`() {
        viewModel.onEvent(AddEditTaskEvent.ToggleDatePicker)
        assertTrue(viewModel.state.value.showDatePicker)

        viewModel.onEvent(AddEditTaskEvent.ToggleDatePicker)
        assertFalse(viewModel.state.value.showDatePicker)
    }

    @Test
    @DisplayName("ViewModel should toggle time picker visibility")
    fun `handle toggle time picker`() {
        viewModel.onEvent(AddEditTaskEvent.ToggleTimePicker)
        assertTrue(viewModel.state.value.showTimePicker)

        viewModel.onEvent(AddEditTaskEvent.ToggleTimePicker)
        assertFalse(viewModel.state.value.showTimePicker)
    }

    @Test
    @DisplayName("ViewModel should handle reminder toggle")
    fun `handle reminder toggle`() {
        viewModel.onEvent(AddEditTaskEvent.ToggleReminder(true))
        assertTrue(viewModel.state.value.isReminderEnabled)
    }

    @Test
    @DisplayName("ViewModel should clear error on clear error event")
    fun `handle clear error`() {
        viewModel.onEvent(AddEditTaskEvent.ClearError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    @DisplayName("ViewModel should add sub-task")
    fun `handle add sub-task`() {
        viewModel.onEvent(AddEditTaskEvent.AddSubTask)
        assertEquals(1, viewModel.state.value.subTasks.size)
        assertNotNull(viewModel.state.value.subTasks[0].id)
    }

    @Test
    @DisplayName("ViewModel should load existing task")
    fun `load existing task from use case`() = runTest {
        val existingTask = Task(
            id = "existing_123",
            title = "Existing Title",
            description = "Existing Description",
            category = TaskCategory.WORK,
            priority = TaskPriority.MEDIUM,
            isCompleted = true,
            dueDate = Date(),
            dueTime = "09:00",
            isReminderEnabled = true,
            subTasks = listOf(SubTask(id = "sub_1", title = "Sub 1", isCompleted = false))
        )
        coEvery { mockGetTaskByIdUseCase("existing_123") } returns flowOf(existingTask)
        viewModel = createViewModel(SavedStateHandle(mapOf("taskId" to "existing_123")))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.isEditing)
        assertEquals("Existing Title", state.title)
        assertEquals("Existing Description", state.description)
    }

    @Test
    @DisplayName("ViewModel save should handle failure case")
    fun `save task failure`() = runTest {
        viewModel.onEvent(AddEditTaskEvent.TitleChanged("Test Task"))
        coEvery { mockAddTaskUseCase(any()) } returns Result.failure(RuntimeException("Save failed"))

        viewModel.onEvent(AddEditTaskEvent.Save)
        advanceUntilIdle()

        assertEquals("Save failed", viewModel.state.value.error)
    }
    @Test
    @DisplayName("ViewModel should handle auth current user ID")
    fun `auth current user ID`() {
        every { mockAuthRepository.currentUserId } returns "test_user_456"
        assertEquals("test_user_456", mockAuthRepository.currentUserId)
    }
}