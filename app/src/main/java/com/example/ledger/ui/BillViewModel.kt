package com.example.ledger.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledger.data.AppDatabase
import com.example.ledger.data.Asset
import com.example.ledger.data.Bill
import com.example.ledger.data.BillRepository
import com.example.ledger.data.ExportRepository
import com.example.ledger.data.RecurringTemplate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BillViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = BillRepository(AppDatabase.get(app))
    private val exporter = ExportRepository(app)

    val bills = repo.allBills.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val templates = repo.allTemplates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val summary = repo.summaryOfMonth().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val budget = repo.budgetOfMonth().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val trend = repo.monthlyTrend.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val assets = repo.allAssets.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchResults = MutableStateFlow<List<Bill>>(emptyList())
    val searchResults: StateFlow<List<Bill>> = _searchResults

    init {
        viewModelScope.launch { repo.generateRecurringBills() }
    }

    fun addBill(b: Bill)                  = viewModelScope.launch { repo.addBill(b) }
    fun updateBill(b: Bill)               = viewModelScope.launch { repo.updateBill(b) }
    fun deleteBill(b: Bill)               = viewModelScope.launch { repo.deleteBill(b) }
    fun addTemplate(t: RecurringTemplate) = viewModelScope.launch { repo.addTemplate(t) }
    fun deleteTemplate(t: RecurringTemplate) = viewModelScope.launch { repo.deleteTemplate(t) }
    fun saveBudget(cents: Long)           = viewModelScope.launch { repo.saveBudget(cents) }
    fun addAsset(a: Asset)                = viewModelScope.launch { repo.addAsset(a) }
    fun updateAsset(a: Asset)             = viewModelScope.launch { repo.updateAsset(a) }
    fun deleteAsset(a: Asset)             = viewModelScope.launch { repo.deleteAsset(a) }

    fun search(query: String) = viewModelScope.launch {
        _searchResults.value = if (query.isBlank()) emptyList() else repo.searchBills(query)
    }

    fun exportBills(uri: Uri) = viewModelScope.launch {
        exporter.export(uri, repo.getAllBillsOnce())
    }
}
