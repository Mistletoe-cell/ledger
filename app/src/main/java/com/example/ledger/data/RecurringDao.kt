package com.example.ledger.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringDao {
    @Query("SELECT * FROM recurring_templates ORDER BY dayOfMonth")
    fun getAll(): Flow<List<RecurringTemplate>>

    @Query("SELECT * FROM recurring_templates")
    suspend fun getAllOnce(): List<RecurringTemplate>

    @Insert
    suspend fun insert(template: RecurringTemplate)

    @Update
    suspend fun update(template: RecurringTemplate)

    @Delete
    suspend fun delete(template: RecurringTemplate)
}
