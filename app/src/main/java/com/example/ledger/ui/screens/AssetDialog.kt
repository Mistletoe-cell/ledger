package com.example.ledger.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ledger.data.Asset

/** 常用资产分类快捷选项；也可以完全自己输入 */
private val QUICK_CATEGORIES = listOf("余额宝", "银行活期", "基金", "股票", "微信零钱", "现金")

/**
 * 添加 / 编辑资产共用一个弹窗。
 * asset 为 null 表示新增；传入 asset 表示编辑（可删除）。
 */
@Composable
fun AssetDialog(
    asset: Asset?,
    onDismiss: () -> Unit,
    onSave: (Asset) -> Unit,
    onDelete: ((Asset) -> Unit)? = null
) {
    var category by remember(asset) { mutableStateOf(asset?.category ?: "") }
    var amount by remember(asset) { mutableStateOf(asset?.amountCents?.let { "%.2f".format(it / 100.0) } ?: "") }
    var note by remember(asset) { mutableStateOf(asset?.note ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete && asset != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("确认删除") },
            text = { Text("删除后无法恢复，确定删除「${asset.category}」吗？") },
            confirmButton = {
                TextButton(onClick = { onDelete?.invoke(asset); confirmDelete = false }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("取消") } }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (asset == null) "添加资产" else "编辑资产") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("分类名称") },
                    placeholder = { Text("如：余额宝、基金、房贷负债") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("常用分类（点一下填入）：", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    QUICK_CATEGORIES.forEach {
                        FilterChip(
                            selected = category == it,
                            onClick = { category = it },
                            label = { Text(it) },
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("当前金额（元）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    placeholder = { Text("如：招商银行卡、持有份额") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (asset != null && onDelete != null) {
                    TextButton(onClick = { confirmDelete = true }, shape = RoundedCornerShape(8.dp)) {
                        Text("删除这项资产", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = yuanToCents(amount)
                val name = category.trim()
                if (name.isNotBlank() && cents != null) {
                    onSave(
                        asset?.copy(category = name, amountCents = cents, note = note.trim(), updatedAt = System.currentTimeMillis())
                            ?: Asset(category = name, amountCents = cents, note = note.trim())
                    )
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
