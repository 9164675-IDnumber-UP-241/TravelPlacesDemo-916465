package ua.opu.travelplacesdemo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.opu.travelplacesdemo.data.TaskPriority
import ua.opu.travelplacesdemo.data.repository.TaskRepository

class TasksViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    val tasksListUiState: StateFlow<TasksListUiState> = repository.tasks
        .map { TasksListUiState(tasks = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TasksListUiState()
        )

    private val _addEditTaskUiState = MutableStateFlow(AddEditTaskUiState())
    val addEditTaskUiState: StateFlow<AddEditTaskUiState> = _addEditTaskUiState.asStateFlow()

    private val _selectedTaskId = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val taskDetailsUiState: StateFlow<TaskDetailsUiState> = _selectedTaskId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(TaskDetailsUiState())
            } else {
                repository.getTaskById(id).map { TaskDetailsUiState(task = it) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TaskDetailsUiState()
        )

    fun prepareNewTask() {
        _addEditTaskUiState.value = AddEditTaskUiState(isEditMode = false)
    }

    fun prepareEditTask(taskId: Int) {
        viewModelScope.launch {
            val task = repository.getTaskOnce(taskId) ?: return@launch

            _addEditTaskUiState.value = AddEditTaskUiState(
                taskId = task.id,
                title = task.title,
                description = task.description,
                priority = task.priority,
                isEditMode = true
            )
        }
    }

    fun prepareDetails(taskId: Int) {
        _selectedTaskId.value = taskId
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

        viewModelScope.launch {
            val editId = state.taskId

            if (state.isEditMode && editId != null) {
                val existing = repository.getTaskOnce(editId) ?: return@launch

                repository.updateTask(
                    existing.copy(
                        title = state.title.trim(),
                        description = state.description.trim(),
                        priority = state.priority
                    )
                )
            } else {
                repository.addTask(
                    title = state.title.trim(),
                    description = state.description.trim(),
                    priority = state.priority
                )
            }
        }
    }

    fun toggleDone(taskId: Int) {
        viewModelScope.launch {
            val task = repository.getTaskOnce(taskId) ?: return@launch
            repository.updateTask(task.copy(isDone = !task.isDone))
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            val task = repository.getTaskOnce(taskId) ?: return@launch
            repository.deleteTask(task)
        }
    }
}