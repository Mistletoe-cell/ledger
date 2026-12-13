package com.example.ledger.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ledger.data.Asset
import com.example.ledger.data.AssetBalance
import com.example.ledger.ui.BillViewModel
import com.example.ledger.ui.components.assetColor
import com.example.ledger.ui.components.assetIcon

@Composable
fun AssetScreen(
    vm: BillViewModel,
    onAdd: () -> Unit,
    onEdit: (Asset) -> Unit
) {
    val assets by vm.assetBalances.collectAsState()
    val total = assets.sumOf { it.balanceCents }
    var confirmDelete by remember { mutableStateOf<AssetBalance?>(null) }

    if (confirmDelete != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("确认删除") },
            text = { Text("确定删除「${confirmDelete!!.category}」这项资产吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    val a = confirmDelete!!
                    vm.deleteAsset(Asset(id = a.id, category = a.category, amountCents = a.amountCents,
                        note = a.note, kind = a.kind))
                    confirmDelete = null
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("取消") } }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "我的资产",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text("流水账户随账单自动更新，估值资产手动录入", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary).padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("总资产（元）", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text("¥${"%,.2f".format(total / 100.0)}", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("共 ${assets.size} 项资产", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                }
            }
        }

        if (assets.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                    Text("还没有资产，点右下角 ＋ 添加", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            item {
                Text("资产分布", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PieChart(assets, total)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        assets.take(6).forEach { a ->
                            val pct = if (total > 0) a.balanceCents * 100.0 / total else 0.0
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(assetColor(a.category)))
                                Spacer(Modifier.width(6.dp))
                                Text(a.category, Modifier.weight(1f), fontSize = 12.sp, maxLines = 1)
                                Text("${"%.0f".format(pct)}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (assets.size > 6) {
                            Text("等 ${assets.size} 项", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Text("资产明细", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            }
            items(assets) { a ->
                val color = assetColor(a.category)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            // 编辑时带入当前派生余额，保存即完成一次对账（基准推进到现在）
                            onEdit(Asset(id = a.id, category = a.category, amountCents = a.balanceCents,
                                note = a.note, kind = a.kind))
                        }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) { Text(assetIcon(a.category), color = color, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(a.category, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(6.dp))
                            Text(if (a.kind == 1) "估值" else "流水", fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val detail = if (a.kind == 1) "手动估值"
                            else "基准 ¥${"%,.2f".format(a.amountCents / 100.0)} · 流水 ${flowText(a.flowCents)}"
                        Text(detail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    Text("¥${"%,.2f".format(a.balanceCents / 100.0)}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = { confirmDelete = a }) {
                        Icon(Icons.Default.Delete, "删除", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** 净流水文案：正数为 +，负数为 −，0 显示持平 */
private fun flowText(cents: Long): String = when {
    cents > 0 -> "+¥${"%,.2f".format(cents / 100.0)}"
    cents < 0 -> "−¥${"%,.2f".format(-cents / 100.0)}"
    else -> "持平"
}

/** 实心扇形图（饼图）：按派生余额占比画弧，同一分类颜色由 assetColor 稳定映射 */
@Composable
fun PieChart(data: List<AssetBalance>, total: Long) {
    val sizeDp = 132.dp
    Canvas(modifier = Modifier.size(sizeDp)) {
        val sz = Size(this.size.minDimension, this.size.minDimension)
        if (total <= 0) {
            drawCircle(color = Color(0xFFE5E7EB), radius = this.size.minDimension / 2)
            return@Canvas
        }
        var start = -90f
        data.forEach { a ->
            val sweep = (a.balanceCents.toFloat() / total) * 360f
            if (sweep > 0f) {
                drawArc(
                    color = assetColor(a.category),
                    startAngle = start,
                    sweepAngle = sweep,
                    useCenter = true,
                    size = sz
                )
                start += sweep
            }
        }
    }
}
