package com.example.ledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 一项资产/账户。
 * category 可自定义（微信零钱/银行活期/基金/股票/任意名字）。
 * 金额单位统一为"分"，避免浮点误差。
 *
 * kind：
 *   0 = 流水型账户——余额 = 期初 + 该账户所有账单流水（支出减、收入加），实时派生
 *   1 = 估值型资产——余额只取手填的当前估值，不参与流水派生（基金/股票等按市值录入）
 * baseDate：期初金额对应的起始日期（毫秒），早于该日期的流水不计入，避免补记旧账重复扣减
 */
@Entity(tableName = "assets")
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val amountCents: Long,
    val note: String = "",
    val kind: Int = 0,
    val baseDate: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
