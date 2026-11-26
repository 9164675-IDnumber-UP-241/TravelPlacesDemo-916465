package ua.opu.travelplacesdemo.data.mapper

import ua.opu.travelplacesdemo.data.Task
import ua.opu.travelplacesdemo.data.local.TaskEntity

fun TaskEntity.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        priority = priority,
        isDone = isDone
    )
}

fun Task.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        title = title,
        description = description,
        priority = priority,
        isDone = isDone
    )
}