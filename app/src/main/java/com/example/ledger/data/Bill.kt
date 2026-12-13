package com.example.ledger.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** type：0=支出，1=收入；金额单位统一为"分"，避免浮点误差 */
@Entity(tableName = "bills", indices = [Index(value = ["type", "date"]), Index(value = ["assetId"])])
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val type: Int,
    val category: String,
    val date: Long,
    val note: String = "",
    val recurringId: Long = 0,
    /** 支付/入账账户对应的 Asset.id；0=未指定（不参与任何资产余额计算） */
    val assetId: Long = 0
)
