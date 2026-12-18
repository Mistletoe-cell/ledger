package com.example.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ledger.data.Asset
import com.example.ledger.data.Bill
import com.example.ledger.ui.BillViewModel
import com.example.ledger.ui.screens.*
import com.example.ledger.ui.theme.LedgerTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LedgerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { LedgerApp() }
            }
        }
    }
}

@Composable
fun LedgerApp(vm: BillViewModel = viewModel()) {
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Bill?>(null) }
    var showTemplate by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var showAsset by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<Asset?>(null) }
    val assets by vm.assets.collectAsState()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) vm.exportBills(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.importBills(uri) }

    // FAB 行为随标签切换：资产页加资产，其它页记一笔
    val fabLabel = if (tab == 3) "添加资产" else "记一笔"

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (tab == 3) showAsset = true else showAdd = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) { Icon(Icons.Default.Add, fabLabel) }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Home, null) }, label = { Text("首页") }, alwaysShowLabel = true)
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.List, null) }, label = { Text("账单") }, alwaysShowLabel = true)
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.DateRange, null) }, label = { Text("固定") }, alwaysShowLabel = true)
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, null) }, label = { Text("资产") }, alwaysShowLabel = true)
                NavigationBarItem(selected = tab == 4, onClick = { tab = 4 },
                    icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("汇总") }, alwaysShowLabel = true)
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(vm,
                    onEdit = { editing = it },
                    onExport = { exportLauncher.launch("账单备份_${LocalDate.now()}.csv") },
                    onImport = { importLauncher.launch(arrayOf("text/csv", "text/*", "application/vnd.ms-excel", "*/*")) },
                    onBudget = { showBudget = true })
                1 -> ListScreen(vm, onEdit = { editing = it })
                2 -> RecurringScreen(vm, onAddTemplate = { showTemplate = true })
                3 -> AssetScreen(vm, onAdd = { showAsset = true }, onEdit = { editingAsset = it })
                4 -> SummaryScreen(vm)
            }
        }
    }

    if (showAdd) {
        BillDialog(bill = null, assets = assets,
            onDismiss = { showAdd = false },
            onSave = { vm.addBill(it); showAdd = false },
            onAddAsset = { vm.addAsset(it) })
    }
    editing?.let { bill ->
        BillDialog(bill = bill, assets = assets,
            onDismiss = { editing = null },
            onSave = { vm.updateBill(it); editing = null },
            onDelete = { vm.deleteBill(it); editing = null },
            onAddAsset = { vm.addAsset(it) })
    }
    if (showTemplate) {
        TemplateDialog(
            onDismiss = { showTemplate = false },
            onSave = { vm.addTemplate(it); showTemplate = false })
    }
    if (showBudget) {
        val current by vm.budget.collectAsState()
        BudgetDialog(currentCents = current?.amountCents,
            onDismiss = { showBudget = false },
            onSave = { vm.saveBudget(it); showBudget = false })
    }
    if (showAsset) {
        AssetDialog(asset = null,
            onDismiss = { showAsset = false },
            onSave = { vm.addAsset(it); showAsset = false })
    }
    editingAsset?.let { a ->
        AssetDialog(asset = a,
            onDismiss = { editingAsset = null },
            onSave = { vm.updateAsset(it); editingAsset = null },
            onDelete = { vm.deleteAsset(it); editingAsset = null })
    }

    val importResult by vm.importResult.collectAsState()
    importResult?.let { r ->
        AlertDialog(
            onDismissRequest = { vm.dismissImportResult() },
            title = { Text("导入完成") },
            text = {
                Column {
                    Text("成功导入 ${r.imported} 笔，跳过重复 ${r.skipped} 笔")
                    if (r.errors.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("${r.errors.size} 行未能识别：", color = MaterialTheme.colorScheme.error)
                        r.errors.take(6).forEach { Text("· $it", fontSize = 12.sp) }
                        if (r.errors.size > 6) {
                            Text("……其余 ${r.errors.size - 6} 行已省略", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.dismissImportResult() }) { Text("知道了") }
            }
        )
    }
}
