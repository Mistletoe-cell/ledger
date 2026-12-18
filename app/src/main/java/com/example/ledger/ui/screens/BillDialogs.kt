package com.example.ledger.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ledger.data.Asset
import com.example.ledger.data.Bill
import com.example.ledger.data.RecurringTemplate
import java.math.BigDecimal
import java.math.RoundingMode

private val CATEGORIES = listOf("餐饮", "交通", "购物", "居家", "娱乐", "医疗", "教育", "工资", "其他")

/** 元转分：必须走 BigDecimal，直接 (a*100).toLong() 会因 0.29*100=28.999... 丢一分 */
fun yuanToCents(s: String): Long? = s.toDoubleOrNull()?.let {
    BigDecimal.valueOf(it).setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
}

@Composable
fun BillDialog(bill: Bill?, assets: List<Asset>, onDismiss: () -> Unit, onSave: (Bill) -> Unit,
               onDelete: ((Bill) -> Unit)? = null, onAddAsset: ((Asset) -> Unit)? = null) {
    var amount by remember(bill) { mutableStateOf(bill?.amountCents?.let { "%.2f".format(it / 100.0) } ?: "") }
    var type by remember(bill) { mutableIntStateOf(bill?.type ?: 0) }
    var category by remember(bill) { mutableStateOf(bill?.category ?: "餐饮") }
    var note by remember(bill) { mutableStateOf(bill?.note ?: "") }
    var assetId by remember(bill) { mutableLongStateOf(bill?.assetId ?: 0L) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showQuickAdd by remember { mutableStateOf(false) }
    var pendingAssetName by remember { mutableStateOf<String?>(null) }

    // 新建账户后 assets 列表刷新，按名字找到新账户并自动选中
    LaunchedEffect(assets, pendingAssetName) {
        pendingAssetName?.let { name ->
            assets.firstOrNull { it.category == name }?.let { created ->
                assetId = created.id
                pendingAssetName = null
            }
        }
    }

    if (confirmDelete && bill != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("确认删除") },
            text = { Text("删除后无法恢复，确定要删除这笔账单吗？") },
            confirmButton = {
                TextButton(onClick = { onDelete?.invoke(bill); confirmDelete = false }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("取消") } }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (bill == null) "记一笔" else "编辑账单") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("金额（元）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == 0, onClick = { type = 0 }, label = { Text("支出") })
                    FilterChip(selected = type == 1, onClick = { type = 1 }, label = { Text("收入") })
                }
                Text("分类：", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    CATEGORIES.forEach {
                        FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it) })
                    }
                }
                Text("支付账户（可选，选了会实时计入该账户余额）：", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    FilterChip(selected = assetId == 0L, onClick = { assetId = 0L }, label = { Text("未指定") })
                    assets.forEach { a ->
                        FilterChip(selected = assetId == a.id, onClick = { assetId = a.id }, label = { Text(a.category) })
                    }
                    // 现场新建账户：没有账户时也能直接建一个并自动选中
                    FilterChip(
                        selected = false,
                        onClick = { showQuickAdd = true },
                        label = { Text("＋新建账户") },
                        leadingIcon = { Icon(Icons.Default.Add, null) }
                    )
                }
                OutlinedTextField(value = note, onValueChange = { note = it },
                    label = { Text("备注（可选）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (bill != null && onDelete != null) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("删除这笔", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = yuanToCents(amount)
                if (cents != null && cents > 0) {
                    onSave(bill?.copy(amountCents = cents, type = type, category = category, note = note, assetId = assetId)
                        ?: Bill(amountCents = cents, type = type, category = category,
                                date = System.currentTimeMillis(), note = note, assetId = assetId))
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )

    // 现场新建支付账户（叠加在记账弹窗之上）
    if (showQuickAdd) {
        QuickAddAssetDialog(
            onDismiss = { showQuickAdd = false },
            onSave = { newAsset ->
                onAddAsset?.invoke(newAsset)
                pendingAssetName = newAsset.category
                showQuickAdd = false
            }
        )
    }
}

/** 记账弹窗里用的精简建账户表单：只填名字和期初余额，默认流水账户 */
@Composable
private fun QuickAddAssetDialog(onDismiss: () -> Unit, onSave: (Asset) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("0") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建支付账户") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("账户名称（如：微信零钱、支付宝、工资卡）", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("微信零钱", "支付宝", "银行卡", "现金").forEach {
                        FilterChip(selected = name == it, onClick = { name = it },
                            label = { Text(it) }, modifier = Modifier.padding(end = 6.dp))
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("账户名称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("期初余额（元）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("建成流水账户，之后记的账会自动加减余额。",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = yuanToCents(amount) ?: 0L
                if (name.isNotBlank()) onSave(Asset(category = name.trim(), amountCents = cents, kind = 0))
            }) { Text("创建并选用") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
fun TemplateDialog(onDismiss: () -> Unit, onSave: (RecurringTemplate) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf("房租") }
    var day by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加每月固定账单") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("金额（元）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == 0, onClick = { type = 0 }, label = { Text("支出") })
                    FilterChip(selected = type == 1, onClick = { type = 1 }, label = { Text("收入") })
                }
                OutlinedTextField(value = day, onValueChange = { day = it },
                    label = { Text("每月几号（1-31）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it },
                    label = { Text("分类") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it },
                    label = { Text("备注（可选）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("说明：每次打开 App 会自动补齐当月及之前缺失的月份。",
                    style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = yuanToCents(amount)
                val d = day.toIntOrNull()
                if (cents != null && cents > 0 && d != null && d in 1..31) {
                    onSave(RecurringTemplate(amountCents = cents, type = type,
                        category = category, dayOfMonth = d, note = note))
                }
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
