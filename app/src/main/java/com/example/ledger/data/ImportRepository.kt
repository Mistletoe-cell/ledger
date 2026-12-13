package com.example.ledger.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.ZoneId

/** 一次导入的统计结果：成功条数 / 因重复跳过条数 / 解析失败的行 */
data class ImportResult(
    val imported: Int = 0,
    val skipped: Int = 0,
    val errors: List<String> = emptyList()
)

/** 去重键：同一天、同类型、同分类、同金额、同备注视为同一笔 */
internal fun Bill.dedupKey(): String = "$date|$type|$category|$amountCents|${note.trim()}"

data class ParsedBills(val bills: List<Bill>, val errors: List<String>)

class ImportRepository(private val context: Context) {

    /** 只读解析，不写库；写库与去重由 ViewModel 负责 */
    suspend fun parse(uri: Uri): ParsedBills = withContext(Dispatchers.IO) {
        val raw = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
        } catch (e: Exception) {
            null
        }
        if (raw == null) {
            return@withContext ParsedBills(emptyList(), listOf("无法读取所选文件"))
        }

        // 去掉导出时写入的 UTF-8 BOM，否则第一行日期会解析失败
        val lines = raw.removePrefix("\uFEFF").lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) {
            return@withContext ParsedBills(emptyList(), listOf("文件为空"))
        }

        val bills = mutableListOf<Bill>()
        val errors = mutableListOf<String>()

        // 有表头就跳过第一行；没有表头也兼容（老备份或手工整理的文件）
        val header = parseCsvLine(lines.first())
        val startIndex = if (header.any { it.contains("日期") } && header.any { it.contains("金额") }) 1 else 0

        for (i in startIndex until lines.size) {
            val lineNo = i + 1
            val cols = parseCsvLine(lines[i])
            if (cols.size < 4) {
                errors.add("第 $lineNo 行：列数不足，应为 日期,收支,分类,金额,备注")
                continue
            }

            val dateStr = cols[0]
            val typeStr = cols[1]
            val category = cols[2].ifBlank { "其他" }
            val amountStr = cols[3]
            val note = if (cols.size > 4) cols[4] else ""

            val date = try {
                if (dateStr.contains("/")) {
                    val p = dateStr.split("/").map { it.trim().toInt() }
                    LocalDate.of(p[0], p[1], p[2])
                } else {
                    LocalDate.parse(dateStr.trim())
                }
            } catch (e: Exception) {
                errors.add("第 $lineNo 行：日期无法识别（$dateStr）")
                continue
            }

            val type = when {
                typeStr.contains("收") || typeStr.equals("income", ignoreCase = true) -> 1
                typeStr.contains("支") || typeStr.equals("expense", ignoreCase = true) -> 0
                else -> {
                    errors.add("第 $lineNo 行：收支无法识别（$typeStr）")
                    continue
                }
            }

            val cents = try {
                val cleaned = amountStr.replace("¥", "").replace("￥", "")
                    .replace(" ", "").replace(",", "")
                BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP)
                    .movePointRight(2).longValueExact()
            } catch (e: Exception) {
                errors.add("第 $lineNo 行：金额无法识别（$amountStr）")
                continue
            }
            if (cents <= 0) {
                errors.add("第 $lineNo 行：金额必须大于 0")
                continue
            }

            val millis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            bills.add(
                Bill(
                    amountCents = cents, type = type, category = category,
                    date = millis, note = note
                )
            )
        }

        ParsedBills(bills, errors)
    }

    /** 支持引号包裹字段和转义双引号，兼容手工修改过的备份 */
    private fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    out.add(sb.toString().trim())
                    sb.setLength(0)
                }
                else -> sb.append(c)
            }
            i++
        }
        out.add(sb.toString().trim())
        return out
    }
}
