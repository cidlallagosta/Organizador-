package com.example.data

import kotlinx.coroutines.flow.Flow

class OrganizerRepository(
  private val taskDao: TaskDao,
  private val eventDao: EventDao,
  private val noteDao: NoteDao,
) {
  val allTasks: Flow<List<TaskEntity>> = taskDao.observeAllTasks()
  val allEvents: Flow<List<EventEntity>> = eventDao.observeAllEvents()
  val allNotes: Flow<List<NoteEntity>> = noteDao.observeAllNotes()

  suspend fun saveTask(task: TaskEntity): Long {
    val now = System.currentTimeMillis()
    return if (task.id == 0L) {
      taskDao.insertTask(task.copy(createdAt = now, updatedAt = now))
    } else {
      taskDao.updateTask(task.copy(updatedAt = now))
      task.id
    }
  }

  suspend fun toggleTaskCompleted(task: TaskEntity) {
    taskDao.updateTask(
      task.copy(completed = !task.completed, updatedAt = System.currentTimeMillis())
    )
  }

  suspend fun toggleSubtask(task: TaskEntity, subtaskId: String) {
    val items = ChecklistItem.listFromJson(task.subtasksJson)
    val updated = items.map { if (it.id == subtaskId) it.copy(done = !it.done) else it }
    taskDao.updateTask(
      task.copy(
        subtasksJson = ChecklistItem.listToJson(updated),
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteTask(task: TaskEntity) = taskDao.deleteTask(task)

  suspend fun restoreTask(task: TaskEntity) = taskDao.insertTask(task)

  suspend fun clearCompletedTasks() = taskDao.deleteCompletedTasks()

  suspend fun saveEvent(event: EventEntity): Long {
    val now = System.currentTimeMillis()
    return if (event.id == 0L) {
      eventDao.insertEvent(event.copy(createdAt = now, updatedAt = now))
    } else {
      eventDao.updateEvent(event.copy(updatedAt = now))
      event.id
    }
  }

  suspend fun deleteEvent(event: EventEntity) = eventDao.deleteEvent(event)

  suspend fun restoreEvent(event: EventEntity) = eventDao.insertEvent(event)

  suspend fun saveNote(note: NoteEntity): Long {
    val now = System.currentTimeMillis()
    return if (note.id == 0L) {
      noteDao.insertNote(note.copy(createdAt = now, updatedAt = now))
    } else {
      noteDao.updateNote(note.copy(updatedAt = now))
      note.id
    }
  }

  suspend fun toggleNotePinned(note: NoteEntity) {
    noteDao.updateNote(note.copy(pinned = !note.pinned, updatedAt = System.currentTimeMillis()))
  }

  suspend fun toggleNoteChecklistItem(note: NoteEntity, itemId: String) {
    val items = ChecklistItem.listFromJson(note.checklistJson)
    val updated = items.map { if (it.id == itemId) it.copy(done = !it.done) else it }
    noteDao.updateNote(
      note.copy(
        checklistJson = ChecklistItem.listToJson(updated),
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)

  suspend fun restoreNote(note: NoteEntity) = noteDao.insertNote(note)
}
