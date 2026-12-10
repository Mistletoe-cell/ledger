package com.example.ledger.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun BudgetDialog(currentCents: Long?, onDismiss: () -> Unit, onSave: (Long) -> Unit) {
    var amount = remember { mutableStateOf(currentCents?.let { "%.2f".format(it / 100.0) } ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置本月预算") },
        text = {
            Column {
                OutlinedTextField(value = amount.value, onValueChange = { amount.value = it },
                    label = { Text("预算金额（元）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("超支时首页会用红色提示你。")
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cents = yuanToCents(amount.value)
                if (cents != null && cents > 0) onSave(cents)
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
