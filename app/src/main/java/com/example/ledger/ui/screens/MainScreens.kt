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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ledger.data.Bill
import com.example.ledger.data.CategorySum
import com.example.ledger.data.MonthlySum
import com.example.ledger.ui.BillViewModel
import com.example.ledger.ui.components.AmountColor
import com.example.ledger.ui.components.categoryStyle
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun HomeScreen(
    vm: BillViewModel,
    onEdit: (Bill) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onBudget: () -> Unit
) {
    val bills by vm.bills.collectAsState()
    val summary by vm.summary.collectAsState()
    val budget by vm.budget.collectAsState()
    val now = YearMonth.now()
    val zone = ZoneId.systemDefault()
    val monthBills = bills.filter { YearMonth.from(Instant.ofEpochMilli(it.date).atZone(zone)) == now }
    val expense = monthBills.filter { it.type == 0 }.sumOf { it.amountCents }
    val income = monthBills.filter { it.type == 1 }.sumOf { it.amountCents }
    val b = budget
    val pct = if (b != null && b.amountCents > 0) (expense.toFloat() / b.amountCents).coerceIn(0f, 1f) else 0f
    val over = b != null && expense > b.amountCents

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${now.year}年${now.monthValue}月", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Row {
                    IconButton(onClick = onBudget) { Icon(Icons.Default.Savings, "预算", tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = onImport) { Icon(Icons.Default.Upload, "导入", tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = onExport) { Icon(Icons.Default.Download, "导出", tint = MaterialTheme.colorScheme.primary) }
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary).padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("本月支出", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text("¥${"%,.2f".format(expense / 100.0)}", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("收入 ¥${"%,.2f".format(income / 100.0)}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                        Text("结余 ¥${"%,.2f".format((income - expense) / 100.0)}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    }
                    if (b != null) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                Modifier.fillMaxWidth(pct).fillMaxHeight().clip(CircleShape)
                                    .background(if (over) MaterialTheme.colorScheme.error else Color.White)
                            )
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("预算 ¥${"%,.0f".format(b.amountCents / 100.0)}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            Text("${"%.0f".format(pct * 100)}%", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                        if (over) {
                            Text("超支 ¥${"%,.2f".format((expense - b.amountCents) / 100.0)}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        item {
            Text("分类汇总", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        }
        if (summary.isEmpty()) {
            item { Text("本月还没有支出记录", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) }
        } else {
            items(summary.take(5)) { s ->
                val style = categoryStyle(s.category)
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(style.color))
                    Spacer(Modifier.width(10.dp))
                    Text(s.category, Modifier.weight(1f), fontSize = 14.sp)
                    Text("¥${"%,.2f".format(s.totalCents / 100.0)}", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = AmountColor.expense)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("最近账单", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${monthBills.size} 笔", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(monthBills.take(15)) { bill -> BillRow(bill, onClick = { onEdit(bill) }) }
    }
}

@Composable
fun ListScreen(vm: BillViewModel, onEdit: (Bill) -> Unit) {
    val bills by vm.bills.collectAsState()
    val results by vm.searchResults.collectAsState()
    var query by remember { mutableStateOf("") }
    LaunchedEffect(query) { delay(200); vm.search(query) }
    val list = if (query.isBlank()) bills else results
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("搜索备注或分类") }, singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (query.isBlank()) "还没有账单，点右下角 ＋ 记一笔" else "没有匹配的账单", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(list) { b -> BillRow(b, onClick = { onEdit(b) }) }
            }
        }
    }
}

@Composable
fun SummaryScreen(vm: BillViewModel) {
    val summary by vm.summary.collectAsState()
    val trend by vm.trend.collectAsState()
    val bills by vm.bills.collectAsState()
    val total = summary.sumOf { it.totalCents }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("支出分析", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        if (summary.isEmpty()) {
            item { Text("本月还没有支出记录", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Box(contentAlignment = Alignment.Center) {
                        DonutChart(summary, total)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("总支出", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("¥${"%,.0f".format(total / 100.0)}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            items(summary) { s ->
                val style = categoryStyle(s.category)
                val pct = if (total > 0) s.totalCents * 100.0 / total else 0.0
                Column(Modifier.padding(vertical = 2.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(style.color))
                        Spacer(Modifier.width(8.dp))
                        Text(s.category, Modifier.weight(1f), fontSize = 13.sp)
                        Text("${"%.1f".format(pct)}%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text("¥${"%,.2f".format(s.totalCents / 100.0)}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AmountColor.expense)
                    }
                    Box(
                        Modifier.fillMaxWidth().height(5.dp).padding(top = 4.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier.fillMaxWidth((pct / 100).toFloat()).fillMaxHeight().clip(CircleShape).background(style.color)
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
        item { Text("每日花费", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        item { DailySpendChart(bills) }
        item { Spacer(Modifier.height(8.dp)) }
        item { Text("近 6 个月趋势", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }
        item { TrendChart(trend) }
    }
}

@Composable
fun RecurringScreen(vm: BillViewModel, onAddTemplate: () -> Unit) {
    val templates by vm.templates.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("每月固定账单", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text("打开 App 自动补齐当月及之前缺失的月份", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (templates.isEmpty()) {
            item { Text("还没有固定账单，点下方按钮添加", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(templates) { t ->
                val style = categoryStyle(t.category)
                val color = if (t.type == 0) AmountColor.expense else AmountColor.income
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface).clickable { }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(4.dp).height(40.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(style.lightBg),
                        contentAlignment = Alignment.Center
                    ) { Text(style.iconText, color = style.color, fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.category, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("每月 ${t.dayOfMonth} 号 · ${if (t.type == 0) "支出" else "收入"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("¥${"%,.0f".format(t.amountCents / 100.0)}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = color)
                    IconButton(onClick = { vm.deleteTemplate(t) }) { Icon(Icons.Default.Delete, "删除", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
        }
        item {
            Button(
                onClick = onAddTemplate,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("＋ 添加固定账单") }
        }
    }
}

@Composable
fun DonutChart(data: List<CategorySum>, total: Long) {
    if (total <= 0) return
    val diameter = 120.dp
    val stroke = 22.dp
    Canvas(modifier = Modifier.size(diameter)) {
        val sz = Size(size.minDimension, size.minDimension)
        drawArc(
            color = Color(0xFFE5E7EB), startAngle = 0f, sweepAngle = 360f,
            useCenter = false, style = Stroke(width = stroke.toPx()), size = sz
        )
        var start = -90f
        data.take(8).forEach { s ->
            val sweep = (s.totalCents.toFloat() / total) * 360f
            drawArc(
                color = categoryStyle(s.category).color,
                startAngle = start, sweepAngle = sweep, useCenter = false,
                style = Stroke(width = stroke.toPx(), cap = StrokeCap.Butt), size = sz
            )
            start += sweep
        }
    }
}

@Composable
fun DailySpendChart(bills: List<Bill>) {
    var rangeDays by remember { mutableIntStateOf(14) }
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    // 按本地日期聚合支出（type=0），缺失的日期补 0，按时间从旧到新排列
    val series = remember(bills, rangeDays, today) {
        val sums = bills.asSequence()
            .filter { it.type == 0 }
            .map { Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() to it.amountCents }
            .groupingBy { it.first }.fold(0L) { acc, pair -> acc + pair.second }
        (rangeDays - 1 downTo 0).map { i ->
            val d = today.minusDays(i.toLong())
            d to (sums[d] ?: 0L)
        }
    }
    val max = series.maxOf { it.second }.coerceAtLeast(1L)
    val total = series.sumOf { it.second }
    val avg = total / rangeDays
    // 柱顶金额缩写：万元用 k、千元保留一位小数，避免柱子太窄时文字重叠
    fun shortAmount(cents: Long): String {
        val yuan = cents / 100.0
        return when {
            yuan >= 10000 -> "${(yuan / 1000).toInt()}k"
            yuan >= 1000 -> "%.1fk".format(yuan / 1000)
            yuan >= 100 -> "%.0f".format(yuan)
            else -> "%.1f".format(yuan)
        }
    }

    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            "合计 ¥${"%,.2f".format(total / 100.0)} · 日均 ¥${"%,.2f".format(avg / 100.0)}",
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(7, 14, 30).forEach { n ->
                FilterChip(
                    selected = rangeDays == n,
                    onClick = { rangeDays = n },
                    label = { Text("近${n}天", fontSize = 11.sp) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                series.forEachIndexed { idx, (date, cents) ->
                    // 柱子最高占 82%，顶部留空间显示金额数字
                    val ratio = (cents.toFloat() / max).coerceIn(0.01f, 0.82f)
                    val isToday = date == today
                    val labelEvery = if (rangeDays <= 7) 1 else if (rangeDays <= 14) 2 else 5
                    val showLabel = isToday || idx % labelEvery == 0
                    val label = if (rangeDays >= 30) "${date.dayOfMonth}" else "${date.monthValue}/${date.dayOfMonth}"
                    // 有花费才显示金额；30 天档柱子窄，隔一根显示一次避免数字挤在一起
                    val showAmount = cents > 0 && (rangeDays < 30 || isToday || idx % 2 == 0)
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // 柱顶金额数字
                        Text(
                            if (showAmount) shortAmount(cents) else "",
                            fontSize = 8.sp,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier.fillMaxWidth(0.7f).fillMaxHeight(ratio)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(
                                    if (isToday) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (showLabel) label else "",
                            fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrendChart(data: List<MonthlySum>) {
    if (data.isEmpty()) { Text("暂无数据", color = MaterialTheme.colorScheme.onSurfaceVariant); return }
    val max = data.maxOf { it.totalCents }.coerceAtLeast(1L)
    val sorted = data.asReversed()
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Box(Modifier.fillMaxWidth().height(130.dp)) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                sorted.forEach { m ->
                    val ratio = (m.totalCents.toFloat() / max).coerceIn(0.02f, 1f)
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Text("¥${"%,.0f".format(m.totalCents / 100.0)}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier.fillMaxWidth(0.65f).fillMaxHeight(ratio)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            sorted.forEach { m -> Text(m.month.removePrefix("20"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
    }
}

@Composable
fun BillRow(bill: Bill, onClick: () -> Unit) {
    val date = Instant.ofEpochMilli(bill.date).atZone(ZoneId.systemDefault()).toLocalDate()
    val style = categoryStyle(bill.category)
    val color = if (bill.type == 0) AmountColor.expense else AmountColor.income
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface).clickable(onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(style.lightBg),
            contentAlignment = Alignment.Center
        ) { Text(style.iconText, color = style.color, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (bill.note.isBlank()) bill.category else "${bill.category} · ${bill.note}",
                fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text("${date.monthValue}月${date.dayOfMonth}日", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            "${if (bill.type == 0) "-" else "+"}¥${"%,.2f".format(bill.amountCents / 100.0)}",
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = color
        )
    }
}
