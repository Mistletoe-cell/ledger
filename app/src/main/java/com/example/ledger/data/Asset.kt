package com.example.ledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 一笔资产（手动录入的余额）。
 * category 可自定义（余额宝/银行活期/基金/股票/任意名字）。
 * 金额单位统一为"分"，避免浮点误差。
 */
@Entity(tableName = "assets")
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val amountCents: Long,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
