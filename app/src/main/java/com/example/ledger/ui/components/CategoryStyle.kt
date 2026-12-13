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

/** 资产分类调色板：自定义分类按名字哈希取色，保证同一名字颜色稳定 */
private val ASSET_PALETTE = listOf(
    Color(0xFF00897B), // teal
    Color(0xFF42A5F5), // blue
    Color(0xFFAB47BC), // purple
    Color(0xFFFF7043), // orange
    Color(0xFF66BB6A), // green
    Color(0xFF26A69A), // cyan
    Color(0xFFEC407A), // pink
    Color(0xFFFFCA28), // amber
    Color(0xFF5C6BC0), // indigo
    Color(0xFF8D6E63)  // brown
)

/** 按分类名返回稳定颜色（同名恒同色），用于扇形图和图标 */
fun assetColor(name: String): Color {
    val idx = (name.hashCode() and 0x7FFFFFFF) % ASSET_PALETTE.size
    return ASSET_PALETTE[idx]
}

/** 资产分类的图标首字：取分类名第一个字符 */
fun assetIcon(name: String): String = name.trim().take(1).ifEmpty { "产" }
