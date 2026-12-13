package com.example.ledger.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    /** 所有资产，按金额倒序（占比大的排前面） */
    @Query("SELECT * FROM assets ORDER BY amountCents DESC")
    fun getAll(): Flow<List<Asset>>

    @Insert
    suspend fun insert(asset: Asset)

    @Update
    suspend fun update(asset: Asset)

    @Delete
    suspend fun delete(asset: Asset)
}
