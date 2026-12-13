package com.example.ledger.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY date DESC")
    fun getAll(): Flow<List<Bill>>

    @Query("SELECT * FROM bills ORDER BY date DESC")
    suspend fun getAllOnce(): List<Bill>

    @Query("SELECT * FROM bills WHERE note LIKE :q OR category LIKE :q ORDER BY date DESC")
    suspend fun search(q: String): List<Bill>

    @Query("""
        SELECT category, SUM(amountCents) AS totalCents FROM bills
        WHERE type = 0 AND date BETWEEN :start AND :end
        GROUP BY category ORDER BY totalCents DESC
    """)
    fun getCategorySummary(start: Long, end: Long): Flow<List<CategorySum>>

    @Query("""
        SELECT strftime('%Y-%m', date/1000, 'unixepoch', 'localtime') AS month,
               SUM(amountCents) AS totalCents
        FROM bills WHERE type = 0
        GROUP BY month ORDER BY month DESC LIMIT 6
    """)
    fun getMonthlyTrend(): Flow<List<MonthlySum>>

    @Insert
    suspend fun insert(bill: Bill)

    @Insert
    suspend fun insertAll(bills: List<Bill>)

    @Update
    suspend fun update(bill: Bill)

    @Delete
    suspend fun delete(bill: Bill)
}
