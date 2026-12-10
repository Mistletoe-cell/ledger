package com.example.ledger.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId

class ExportRepository(private val context: Context) {
    suspend fun export(uri: Uri, bills: List<Bill>) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { os ->
            // BOM 头：让 Excel 正确识别中文
            os.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            os.write("日期,收支,分类,金额,备注\n".toByteArray(Charsets.UTF_8))
            bills.forEach { b ->
                val d = Instant.ofEpochMilli(b.date).atZone(ZoneId.systemDefault()).toLocalDate()
                val safeNote = b.note.replace(",", "，").replace("\n", " ")
                val line = listOf(
                    d.toString(),
                    if (b.type == 0) "支出" else "收入",
                    b.category,
                    "%.2f".format(b.amountCents / 100.0),
                    safeNote
                ).joinToString(",") + "\n"
                os.write(line.toByteArray(Charsets.UTF_8))
            }
        }
    }
}
