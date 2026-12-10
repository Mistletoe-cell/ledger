package com.example.ledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recurring_templates")
data class RecurringTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountCents: Long,
    val type: Int,
    val category: String,
    val dayOfMonth: Int,
    val note: String = "",
    val lastGeneratedMonth: String = ""
)
