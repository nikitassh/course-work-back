package com.businessassistant.services

import com.businessassistant.data.repositories.TaskRepository
import com.businessassistant.domain.models.Task

class TaskService(private val taskRepository: TaskRepository) {

    suspend fun getAllTasks(userId: Int, status: String? = null, priority: String? = null, sort: String? = null): List<Task> {
        return taskRepository.findAllByUser(userId, status, priority, sort)
    }

    suspend fun getTaskById(id: Int, userId: Int): Task {
        val task = taskRepository.findById(id) ?: throw NotFoundException("Task with id $id not found")
        if (task.userId != userId) throw ForbiddenException("You do not have access to this task")
        return task
    }

    suspend fun createTask(
        userId: Int,
        title: String,
        description: String? = null,
        priority: String = "MEDIUM",
        deadline: String? = null
    ): Task {
        if (title.isBlank()) throw ValidationException("Title cannot be blank")
        val validPriorities = setOf("LOW", "MEDIUM", "HIGH")
        if (priority !in validPriorities) throw ValidationException("Priority must be one of: ${validPriorities.joinToString()}")
        return taskRepository.create(userId, title, description, priority, deadline)
    }

    suspend fun updateTask(
        id: Int,
        userId: Int,
        title: String? = null,
        description: String? = null,
        priority: String? = null,
        status: String? = null,
        deadline: String? = null
    ): Task {
        val task = taskRepository.findById(id) ?: throw NotFoundException("Task with id $id not found")
        if (task.userId != userId) throw ForbiddenException("You do not have access to this task")

        if (priority != null) {
            val validPriorities = setOf("LOW", "MEDIUM", "HIGH")
            if (priority !in validPriorities) throw ValidationException("Priority must be one of: ${validPriorities.joinToString()}")
        }
        if (status != null) {
            val validStatuses = setOf("TODO", "IN_PROGRESS", "DONE")
            if (status !in validStatuses) throw ValidationException("Status must be one of: ${validStatuses.joinToString()}")
        }

        return taskRepository.update(id, title, description, priority, status, deadline)
            ?: throw NotFoundException("Task with id $id not found")
    }

    suspend fun deleteTask(id: Int, userId: Int) {
        val task = taskRepository.findById(id) ?: throw NotFoundException("Task with id $id not found")
        if (task.userId != userId) throw ForbiddenException("You do not have access to this task")
        taskRepository.delete(id)
    }
}
