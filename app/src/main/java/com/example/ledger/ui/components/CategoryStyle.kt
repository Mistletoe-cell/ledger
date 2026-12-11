package com.example.ledger.ui.components

import androidx.compose.ui.graphics.Color

/**
 * 每个分类配一个主题色 + 图标首字 + 浅底色。
 * 未匹配的分类走"其他"的灰色。
 */
data class CategoryStyle(
    val label: String,
    val color: Color,
    val iconText: String,
    val lightBg: Color
)

private val MAP = mapOf(
    "餐饮" to CategoryStyle("餐饮", Color(0xFFFF7043), "餐", Color(0xFFFFE0B2)),
    "交通" to CategoryStyle("交通", Color(0xFF42A5F5), "行", Color(0xFFBBDEFB)),
    "购物" to CategoryStyle("购物", Color(0xFFAB47BC), "购", Color(0xFFE1BEE7)),
    "居家" to CategoryStyle("居家", Color(0xFF66BB6A), "家", Color(0xFFC8E6C9)),
    "娱乐" to CategoryStyle("娱乐", Color(0xFFFFCA28), "乐", Color(0xFFFFECB3)),
    "医疗" to CategoryStyle("医疗", Color(0xFFEF5350), "医", Color(0xFFFFCDD2)),
    "教育" to CategoryStyle("教育", Color(0xFF26A69A), "学", Color(0xFFB2DFDB)),
    "工资" to CategoryStyle("工资", Color(0xFF43A047), "薪", Color(0xFFC8E6C9)),
    "房租" to CategoryStyle("房租", Color(0xFFE53935), "房", Color(0xFFFFCDD2)),
    "话费" to CategoryStyle("话费", Color(0xFFFF7043), "话", Color(0xFFFFE0B2)),
    "其他" to CategoryStyle("其他", Color(0xFF78909C), "他", Color(0xFFECEFF1))
)

private val DEFAULT = MAP["其他"]!!

fun categoryStyle(name: String): CategoryStyle = MAP[name] ?: DEFAULT

/** 支出/收入金额颜色，集中管理 */
object AmountColor {
    val expense = Color(0xFFE53935)
    val income = Color(0xFF43A047)
}
