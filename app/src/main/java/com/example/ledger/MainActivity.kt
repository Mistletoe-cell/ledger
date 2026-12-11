package com.example.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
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

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) vm.exportBills(uri) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, "记一笔")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                    icon = { Icon(Icons.Default.Home, null) }, label = { Text("首页") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                    icon = { Icon(Icons.Default.List, null) }, label = { Text("账单") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                    icon = { Icon(Icons.Default.DateRange, null) }, label = { Text("固定") })
                NavigationBarItem(selected = tab == 3, onClick = { tab = 3 },
                    icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("汇总") })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> HomeScreen(vm,
                    onEdit = { editing = it },
                    onExport = { exportLauncher.launch("账单备份_${LocalDate.now()}.csv") },
                    onBudget = { showBudget = true })
                1 -> ListScreen(vm, onEdit = { editing = it })
                2 -> RecurringScreen(vm, onAddTemplate = { showTemplate = true })
                3 -> SummaryScreen(vm)
            }
        }
    }

    if (showAdd) {
        BillDialog(bill = null,
            onDismiss = { showAdd = false },
            onSave = { vm.addBill(it); showAdd = false })
    }
    editing?.let { bill ->
        BillDialog(bill = bill,
            onDismiss = { editing = null },
            onSave = { vm.updateBill(it); editing = null },
            onDelete = { vm.deleteBill(it); editing = null })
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
}
