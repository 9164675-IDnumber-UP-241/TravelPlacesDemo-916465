package ua.opu.travelplacesdemo.ui.viewmodel

import ua.opu.travelplacesdemo.data.Task
import ua.opu.travelplacesdemo.data.TaskPriority

data class TasksListUiState(
    val tasks: List<Task> = emptyList()
)

data class AddEditTaskUiState(
    val taskId: Int? = null,
    val title: String = "",
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isEditMode: Boolean = false
)


data class TaskDetailsUiState(
    val task: Task? = null
)