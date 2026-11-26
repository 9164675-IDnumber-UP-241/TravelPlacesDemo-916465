package ua.opu.travelplacesdemo.data

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val priority: TaskPriority,
    val isDone: Boolean
)

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}

fun TaskPriority.toDisplayName(): String {
    return when (this) {
        TaskPriority.LOW -> "Низький"
        TaskPriority.MEDIUM -> "Середній"
        TaskPriority.HIGH -> "Високий"
    }
}