package ua.opu.travelplacesdemo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import ua.opu.travelplacesdemo.data.TaskPriority


@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val priority: TaskPriority,
    val isDone: Boolean = false
)