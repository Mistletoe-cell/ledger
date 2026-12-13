package com.example.ledger.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Bill::class, RecurringTemplate::class, Budget::class, Asset::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun billDao(): BillDao
    abstract fun recurringDao(): RecurringDao
    abstract fun budgetDao(): BudgetDao
    abstract fun assetDao(): AssetDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS budgets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        month TEXT NOT NULL,
                        amount REAL NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_budgets_month ON budgets (month)")
            }
        }

        /** 2→3：REAL 金额转成整数分，SQLite 不支持改列类型，只能重建表 */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE bills_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        amountCents INTEGER NOT NULL,
                        type INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        date INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        recurringId INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO bills_new
                    SELECT id, CAST(ROUND(amount*100) AS INTEGER), type, category, date, note, recurringId FROM bills
                """.trimIndent())
                db.execSQL("DROP TABLE bills")
                db.execSQL("ALTER TABLE bills_new RENAME TO bills")
                db.execSQL("CREATE INDEX index_bills_type_date ON bills (type, date)")

                db.execSQL("""
                    CREATE TABLE budgets_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        month TEXT NOT NULL,
                        amountCents INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("INSERT INTO budgets_new SELECT id, month, CAST(ROUND(amount*100) AS INTEGER) FROM budgets")
                db.execSQL("DROP TABLE budgets")
                db.execSQL("ALTER TABLE budgets_new RENAME TO budgets")
                db.execSQL("CREATE UNIQUE INDEX index_budgets_month ON budgets (month)")

                db.execSQL("""
                    CREATE TABLE recurring_templates_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        amountCents INTEGER NOT NULL,
                        type INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        dayOfMonth INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        lastGeneratedMonth TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO recurring_templates_new
                    SELECT id, CAST(ROUND(amount*100) AS INTEGER), type, category, dayOfMonth, note, lastGeneratedMonth
                    FROM recurring_templates
                """.trimIndent())
                db.execSQL("DROP TABLE recurring_templates")
                db.execSQL("ALTER TABLE recurring_templates_new RENAME TO recurring_templates")
            }
        }

        /** 3→4：新增资产表，不动老数据 */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS assets (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        category TEXT NOT NULL,
                        amountCents INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }

        /** 4→5：账单加支付账户关联；资产加类型(流水型/估值型)与期初日期。历史账单 assetId=0 归入未指定 */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bills ADD COLUMN assetId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bills_assetId ON bills (assetId)")
                db.execSQL("ALTER TABLE assets ADD COLUMN kind INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE assets ADD COLUMN baseDate INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "ledger.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build().also { instance = it }
        }
    }
}
