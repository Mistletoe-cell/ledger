package com.example.ledger.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    /** 所有资产，按金额倒序（占比大的排前面） */
    @Query("SELECT * FROM assets ORDER BY amountCents DESC")
    fun getAll(): Flow<List<Asset>>

    /**
     * 资产 + 派生余额。
     * 余额 = 手填金额 + Σ(该账户在 baseDate 之后的流水：收入加、支出减)。
     * 账单增删改后 Room 自动重推 Flow，实现"实时更新"；编辑资产时重设金额与 baseDate 即完成重对账。
     */
    @Query("""
        SELECT a.id AS id, a.category AS category, a.amountCents AS amountCents,
               a.note AS note, a.kind AS kind,
               a.amountCents + COALESCE((
                   SELECT SUM(CASE WHEN b.type = 0 THEN -b.amountCents ELSE b.amountCents END)
                   FROM bills b WHERE b.assetId = a.id AND b.date >= a.baseDate
               ), 0) AS balanceCents,
               COALESCE((
                   SELECT SUM(CASE WHEN b.type = 0 THEN -b.amountCents ELSE b.amountCents END)
                   FROM bills b WHERE b.assetId = a.id AND b.date >= a.baseDate
               ), 0) AS flowCents
        FROM assets a
        ORDER BY balanceCents DESC
    """)
    fun getBalances(): Flow<List<AssetBalance>>

    @Insert
    suspend fun insert(asset: Asset)

    @Update
    suspend fun update(asset: Asset)

    @Delete
    suspend fun delete(asset: Asset)
}
