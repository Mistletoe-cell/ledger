package com.example.ledger.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** type：0=支出，1=收入；金额单位统一为"分"，避免浮点误差 */
@Entity(tableName = "bills", indices = [Index(value = ["type", "date"])])
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val type: Int,
    val category: String,
    val date: Long,
    val note: String = "",
    val recurringId: Long = 0
)
