package ua.opu.travelplacesdemo.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.opu.travelplacesdemo.data.Task
import ua.opu.travelplacesdemo.data.TaskPriority
import ua.opu.travelplacesdemo.data.local.TaskDao
import ua.opu.travelplacesdemo.data.local.TaskEntity
import ua.opu.travelplacesdemo.data.mapper.toDomain
import ua.opu.travelplacesdemo.data.mapper.toEntity

class TaskRepository(
    private val taskDao: TaskDao
) {

    val tasks: Flow<List<Task>> = taskDao.getAllTasks().map { list ->
        list.map { it.toDomain() }
    }

    fun getTaskById(id: Int): Flow<Task?> {
        return taskDao.getTaskById(id).map { it?.toDomain() }
    }

    suspend fun getTaskOnce(id: Int): Task? {
        return taskDao.getTaskByIdOnce(id)?.toDomain()
    }

    suspend fun addTask(title: String, description: String, priority: TaskPriority) {
        taskDao.insertTask(
            TaskEntity(
                title = title,
                description = description,
                priority = priority,
                isDone = false
            )
        )
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task.toEntity())
    }
}