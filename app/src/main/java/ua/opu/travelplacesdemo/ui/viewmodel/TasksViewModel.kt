package ua.opu.travelplacesdemo.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ua.opu.travelplacesdemo.data.Task
import ua.opu.travelplacesdemo.data.TaskPriority

class TasksViewModel : ViewModel() {

    private val _tasks = MutableStateFlow(
        listOf(
            Task(1, "Здати лабораторну", "Протокол і репозиторій на GitHub", TaskPriority.HIGH, isDone = false),
            Task(2, "Купити продукти", "Молоко, хліб, яйця", TaskPriority.MEDIUM, isDone = false),
            Task(3, "Прочитати статтю", "", TaskPriority.LOW, isDone = true)
        )
    )

    private val _tasksListUiState = MutableStateFlow(TasksListUiState(tasks = _tasks.value))
    val tasksListUiState: StateFlow<TasksListUiState> = _tasksListUiState.asStateFlow()

    private val _addEditTaskUiState = MutableStateFlow(AddEditTaskUiState())
    val addEditTaskUiState: StateFlow<AddEditTaskUiState> = _addEditTaskUiState.asStateFlow()

    private val _taskDetailsUiState = MutableStateFlow(TaskDetailsUiState())
    val taskDetailsUiState: StateFlow<TaskDetailsUiState> = _taskDetailsUiState.asStateFlow()

    fun prepareNewTask() {
        _addEditTaskUiState.value = AddEditTaskUiState(isEditMode = false)
    }

    fun prepareEditTask(taskId: Int) {
        val task = _tasks.value.firstOrNull { it.id == taskId } ?: return

        _addEditTaskUiState.value = AddEditTaskUiState(
            taskId = task.id,
            title = task.title,
            description = task.description,
            priority = task.priority,
            isEditMode = true
        )
    }

    fun prepareDetails(taskId: Int) {
        val task = _tasks.value.firstOrNull { it.id == taskId }
        _taskDetailsUiState.value = TaskDetailsUiState(task = task)
    }

    fun updateTitle(title: String) {
        _addEditTaskUiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _addEditTaskUiState.update { it.copy(description = description) }
    }

    fun updatePriority(priority: TaskPriority) {
        _addEditTaskUiState.update { it.copy(priority = priority) }
    }

    fun saveTask() {
        val state = _addEditTaskUiState.value

        if (state.title.isBlank()) return

        if (state.isEditMode) {
            updateExistingTask(state)
        } else {
            addNewTask(state)
        }

        refreshListState()
    }

    fun toggleDone(taskId: Int) {
        _tasks.update { list ->
            list.map { if (it.id == taskId) it.copy(isDone = !it.isDone) else it }
        }

        prepareDetails(taskId)
        refreshListState()
    }

    fun deleteTask(taskId: Int) {
        _tasks.update { list -> list.filterNot { it.id == taskId } }
        refreshListState()
    }

    private fun addNewTask(state: AddEditTaskUiState) {
        val newTask = Task(
            id = generateNextId(),
            title = state.title.trim(),
            description = state.description.trim(),
            priority = state.priority,
            isDone = false
        )

        _tasks.update { list -> list + newTask }
    }

    private fun updateExistingTask(state: AddEditTaskUiState) {
        val taskId = state.taskId ?: return

        _tasks.update { list ->
            list.map {
                if (it.id == taskId) {
                    it.copy(
                        title = state.title.trim(),
                        description = state.description.trim(),
                        priority = state.priority
                    )
                } else {
                    it
                }
            }
        }
    }

    private fun refreshListState() {
        _tasksListUiState.value = TasksListUiState(tasks = _tasks.value)
    }

    private fun generateNextId(): Int {
        return (_tasks.value.maxOfOrNull { it.id } ?: 0) + 1
    }
}