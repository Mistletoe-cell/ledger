package com.example.ledger.data

/**
 * 资产的派生余额视图。
 * balanceCents = 手填金额（期初/当前估值） + 该账户基准日后的累计流水（收入加、支出减）。
 * flowCents 为该账户净流水，便于 UI 展示"基准 / 流水 / 当前"三段。
 */
data class AssetBalance(
    val id: Long,
    val category: String,
    val amountCents: Long,
    val note: String,
    val kind: Int,
    val balanceCents: Long,
    val flowCents: Long
)
