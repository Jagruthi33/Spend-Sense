package com.example.spendsense.ui.analytics

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*

@Composable
fun EditIncomeDialog(
    month: String,
    currentIncome: Double,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var incomeText by remember {
        mutableStateOf(currentIncome.toInt().toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Edit Income - $month")
        },
        text = {
            TextField(
                value = incomeText,
                onValueChange = { incomeText = it },
                label = { Text("Income Amount") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val value = incomeText.toDoubleOrNull() ?: 0.0
                    onSave(value)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
