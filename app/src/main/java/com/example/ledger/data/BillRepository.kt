package com.example.ledger.data

import kotlinx.coroutines.flow.Flow
import java.time.YearMonth
import java.time.ZoneId

class BillRepository(private val db: AppDatabase) {

    val allBills: Flow<List<Bill>> = db.billDao().getAll()
    val allTemplates: Flow<List<RecurringTemplate>> = db.recurringDao().getAll()
    val monthlyTrend: Flow<List<MonthlySum>> = db.billDao().getMonthlyTrend()
    val allAssets: Flow<List<Asset>> = db.assetDao().getAll()
    val assetBalances: Flow<List<AssetBalance>> = db.assetDao().getBalances()

    fun budgetOfMonth(): Flow<Budget?> =
        db.budgetDao().observeForMonth(YearMonth.now().toString())

    fun summaryOfMonth(): Flow<List<CategorySum>> {
        val now = YearMonth.now()
        val zone = ZoneId.systemDefault()
        val start = now.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = now.atEndOfMonth().atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
        return db.billDao().getCategorySummary(start, end)
    }

    suspend fun addBill(bill: Bill)                = db.billDao().insert(bill)
    suspend fun addBills(bills: List<Bill>)        = db.billDao().insertAll(bills)
    suspend fun updateBill(bill: Bill)             = db.billDao().update(bill)
    suspend fun deleteBill(bill: Bill)             = db.billDao().delete(bill)
    suspend fun addTemplate(t: RecurringTemplate)  = db.recurringDao().insert(t)
    suspend fun deleteTemplate(t: RecurringTemplate) = db.recurringDao().delete(t)
    suspend fun addAsset(a: Asset)                 = db.assetDao().insert(a)
    /** 编辑资产视为一次"对账"：金额被重设为当前值，基准日推进到现在，之前的流水不再重复计入 */
    suspend fun updateAsset(a: Asset)              = db.assetDao().update(
        a.copy(baseDate = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
    )
    suspend fun deleteAsset(a: Asset)              = db.assetDao().delete(a)
    suspend fun saveBudget(cents: Long) =
        db.budgetDao().save(Budget(month = YearMonth.now().toString(), amountCents = cents))
    suspend fun searchBills(query: String) = db.billDao().search("%$query%")
    suspend fun getAllBillsOnce() = db.billDao().getAllOnce()

    /** 跨月补齐：从上次生成的月份逐月补到当前月，中间没打开 App 也不漏账 */
    suspend fun generateRecurringBills() {
        val now = YearMonth.now()
        for (t in db.recurringDao().getAllOnce()) {
            val start = if (t.lastGeneratedMonth.isBlank()) now
                        else YearMonth.parse(t.lastGeneratedMonth).plusMonths(1)
            var m = start
            while (!m.isAfter(now)) {
                val day = t.dayOfMonth.coerceIn(1, m.atEndOfMonth().dayOfMonth)
                val millis = m.atDay(day).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                db.billDao().insert(
                    Bill(amountCents = t.amountCents, type = t.type, category = t.category,
                         date = millis, note = t.note, recurringId = t.id)
                )
                m = m.plusMonths(1)
            }
            if (t.lastGeneratedMonth != now.toString()) {
                db.recurringDao().update(t.copy(lastGeneratedMonth = now.toString()))
            }
        }
    }
}
