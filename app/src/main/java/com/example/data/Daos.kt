package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
  @Query("SELECT * FROM tasks ORDER BY completed ASC, dueDateEpochDay IS NULL, dueDateEpochDay ASC, createdAt DESC")
  fun observeAllTasks(): Flow<List<TaskEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTask(task: TaskEntity): Long

  @Update
  suspend fun updateTask(task: TaskEntity)

  @Delete
  suspend fun deleteTask(task: TaskEntity)

  @Query("DELETE FROM tasks WHERE completed = 1")
  suspend fun deleteCompletedTasks()
}

@Dao
interface EventDao {
  @Query("SELECT * FROM events ORDER BY dateEpochDay ASC, allDay DESC, startMinutes ASC")
  fun observeAllEvents(): Flow<List<EventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: EventEntity): Long

  @Update
  suspend fun updateEvent(event: EventEntity)

  @Delete
  suspend fun deleteEvent(event: EventEntity)
}

@Dao
interface NoteDao {
  @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
  fun observeAllNotes(): Flow<List<NoteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNote(note: NoteEntity): Long

  @Update
  suspend fun updateNote(note: NoteEntity)

  @Delete
  suspend fun deleteNote(note: NoteEntity)
}
