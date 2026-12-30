package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val description: String = "",
  val category: String = TaskCategory.PERSONAL.key,
  val priority: String = TaskPriority.MEDIUM.key,
  val dueDateEpochDay: Long? = null,
  val dueTimeMinutes: Int? = null,
  val completed: Boolean = false,
  val subtasksJson: String = "[]",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "events")
data class EventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val description: String = "",
  val location: String = "",
  val category: String = TaskCategory.WORK.key,
  val dateEpochDay: Long,
  val startMinutes: Int = 9 * 60,
  val endMinutes: Int = 10 * 60,
  val allDay: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notes")
data class NoteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val content: String = "",
  val category: String = TaskCategory.PERSONAL.key,
  val tint: String = NoteTint.CREAM.key,
  val pinned: Boolean = false,
  val isChecklist: Boolean = false,
  val checklistJson: String = "[]",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)
