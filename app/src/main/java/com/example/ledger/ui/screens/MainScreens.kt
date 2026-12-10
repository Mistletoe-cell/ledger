package com.example.ledger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.example.ledger.data.Bill
import com.example.ledger.data.MonthlySum
import com.example.ledger.ui.BillViewModel
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun HomeScreen(vm: BillViewModel, onAdd: () -> Unit, onEdit: (Bill) -> Unit,
               onExport: () -> Unit, onBudget: () -> Unit) {
    val bills by vm.bills.collectAsState()
    val summary by vm.summary.collectAsState()
    val budget by vm.budget.collectAsState()
    val now = YearMonth.now()
    val zone = ZoneId.systemDefault()
    val monthBills = bills.filter { YearMonth.from(Instant.ofEpochMilli(it.date).atZone(zone)) == now }
    val expense = monthBills.filter { it.type == 0 }.sumOf { it.amountCents }
    val income = monthBills.filter { it.type == 1 }.sumOf { it.amountCents }
    val b = budget
    val over = b != null && expense > b.amountCents

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${now.monthValue} 月概览", style = MaterialTheme.typography.headlineSmall)
            Row {
                IconButton(onClick = onBudget) { Icon(Icons.Default.Savings, "预算") }
                IconButton(onClick = onExport) { Icon(Icons.Default.Download, "导出") }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("本月支出  ¥${"%.2f".format(expense / 100.0)}",
                    style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
                Text("本月收入  ¥${"%.2f".format(income / 100.0)}",
                    style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                if (b != null) {
                    val pct = if (b.amountCents > 0) expense * 100.0 / b.amountCents else 0.0
                    Text("预算 ¥${"%.2f".format(b.amountCents / 100.0)}  已用 ${"%.1f".format(pct)}%",
                        style = MaterialTheme.typography.bodySmall)
                }
                if (over && b != null) {
                    Text("已超预算 ¥${"%.2f".format((expense - b.amountCents) / 100.0)}",
                        color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Button(onClick = onAdd, Modifier.fillMaxWidth()) { Text("＋ 记一笔") }
        Text("分类汇总（支出）", style = MaterialTheme.typography.titleMedium)
        summary.take(5).forEach { s ->
            Row(Modifier.fillMaxWidth()) {
                Text(s.category, Modifier.weight(1f))
                Text("¥${"%.2f".format(s.totalCents / 100.0)}")
            }
        }
        Text("最近账单", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.weight(1f)) {
            items(monthBills.take(20)) { b -> BillRow(b, onClick = { onEdit(b) }) }
        }
    }
}

@Composable
fun ListScreen(vm: BillViewModel, onEdit: (Bill) -> Unit) {
    val bills by vm.bills.collectAsState()
    val results by vm.searchResults.collectAsState()
    var query by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        delay(200)
        vm.search(query)
    }
    val list = if (query.isBlank()) bills else results
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(value = query, onValueChange = { query = it },
            label = { Text("搜索备注或分类") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(8.dp))
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(if (query.isBlank()) "还没有账单，去首页记一笔吧" else "没有匹配的账单")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                items(list) { b -> BillRow(b, onClick = { onEdit(b) }) }
            }
        }
    }
}

@Composable
fun SummaryScreen(vm: BillViewModel) {
    val summary by vm.summary.collectAsState()
    val trend by vm.trend.collectAsState()
    val total = summary.sumOf { it.totalCents }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("本月分类支出", style = MaterialTheme.typography.titleMedium) }
        if (summary.isEmpty()) {
            item { Text("本月还没有支出记录") }
        } else {
            items(summary) { s ->
                val pct = if (total > 0) s.totalCents * 100.0 / total else 0.0
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("${s.category}   ¥${"%.2f".format(s.totalCents / 100.0)}   (${"%.1f".format(pct)}%)")
                    LinearProgressIndicator(progress = { (pct / 100).toFloat() },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
        item { Text("近 6 个月支出趋势", style = MaterialTheme.typography.titleMedium) }
        item { TrendChart(trend) }
    }
}

@Composable
fun RecurringScreen(vm: BillViewModel, onAddTemplate: () -> Unit) {
    val templates by vm.templates.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("每月固定账单", style = MaterialTheme.typography.headlineSmall)
        Text("每次打开 App 会自动补齐当月及之前缺失的月份", style = MaterialTheme.typography.bodySmall)
        Button(onClick = onAddTemplate, Modifier.fillMaxWidth()) { Text("＋ 添加固定账单") }
        LazyColumn(Modifier.weight(1f)) {
            items(templates) { t ->
                ListItem(
                    headlineContent = { Text("${t.category}   ¥${"%.2f".format(t.amountCents / 100.0)}") },
                    supportingContent = { Text("每月 ${t.dayOfMonth} 号 · ${if (t.type == 0) "支出" else "收入"}") },
                    trailingContent = {
                        IconButton(onClick = { vm.deleteTemplate(t) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TrendChart(data: List<MonthlySum>) {
    if (data.isEmpty()) { Text("暂无数据", Modifier.padding(16.dp)); return }
    val max = data.maxOf { it.totalCents }.coerceAtLeast(1L)
    Row(Modifier.fillMaxWidth().height(140.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly) {
        data.forEach { m ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxHeight((m.totalCents.toFloat() / max).coerceIn(0.02f, 1f))
                        .fillMaxWidth(0.6f).background(MaterialTheme.colorScheme.primary, RectangleShape))
                }
                Text(m.month.removePrefix("20"), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun BillRow(bill: Bill, onClick: () -> Unit) {
    val date = Instant.ofEpochMilli(bill.date).atZone(ZoneId.systemDefault()).toLocalDate()
    ListItem(
        headlineContent = { Text("${bill.category}  ${bill.note}") },
        supportingContent = { Text(date.toString()) },
        trailingContent = {
            Text("${if (bill.type == 0) "-" else "+"}¥${"%.2f".format(bill.amountCents / 100.0)}",
                color = if (bill.type == 0) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary)
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}
