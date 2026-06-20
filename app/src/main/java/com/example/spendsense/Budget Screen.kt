package com.example.spendsense.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(onBack: () -> Unit) {

    // 🔹 ViewModel
    val context = LocalContext.current
    val viewModel: BudgetViewModel = viewModel()



    // 🔹 Budget values from Room
    val totalSpent by viewModel.totalSpent.collectAsState(initial = 0.0)
    val weeklySpent by viewModel.weeklySpent.collectAsState(initial = 0.0)
    val monthlyLimit by viewModel.monthlyLimit.collectAsState(initial = 0.0)
    val weeklyLimit by viewModel.weeklyLimit.collectAsState(initial = 0.0)

    // 🔹 Dialog state
    var showMonthlyEdit by remember { mutableStateOf(false) }
    var showWeeklyEdit by remember { mutableStateOf(false) }

    var showAddTransactionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Budget",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            Text(
                text = "Track your spending limits",
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 Monthly Budget
            BudgetCard(
                title = "Monthly Budget",
                limit = monthlyLimit,
                spent = totalSpent,
                accent = Color(0xFF1976D2),
                onEdit = { showMonthlyEdit = true }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 Weekly Budget
            BudgetCard(
                title = "Weekly Budget",
                limit = weeklyLimit,
                spent = weeklySpent,
                accent = Color(0xFF388E3C),
                onEdit = { showWeeklyEdit = true }
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { showAddTransactionDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Transaction")
            }

            Spacer(modifier = Modifier.height(24.dp))

            BudgetTipsCard()
        }
    }

    // 🔹 Monthly Edit Dialog
    if (showMonthlyEdit) {
        EditBudgetDialog(
            title = "Edit Monthly Budget",
            currentValue = monthlyLimit,
            onSave = {
                viewModel.updateBudget("monthly", it)
                showMonthlyEdit = false
            },
            onDismiss = { showMonthlyEdit = false }
        )
    }

    // 🔹 Weekly Edit Dialog
    if (showWeeklyEdit) {
        EditBudgetDialog(
            title = "Edit Weekly Budget",
            currentValue = weeklyLimit,
            onSave = {
                viewModel.updateBudget("weekly", it)
                showWeeklyEdit = false
            },
            onDismiss = { showWeeklyEdit = false }
        )
    }
    if (showAddTransactionDialog) {
        AddTransactionDialog(
            onSave = { amount, category, note ->
                viewModel.addExpense(amount, category, note)
                showAddTransactionDialog = false
            },
            onDismiss = { showAddTransactionDialog = false }
        )
    }

}

/* ---------------------------------------------------- */
/* -------------------- BUDGET CARD ------------------- */
/* ---------------------------------------------------- */

@Composable
fun BudgetCard(
    title: String,
    limit: Double,
    spent: Double,
    accent: Color,
    onEdit: () -> Unit
) {
    val progress =
        if (limit == 0.0) 0f else (spent / limit).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontWeight = FontWeight.Bold)
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Limit: ₹${limit.toInt()}",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = progress,
                color = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Spent ₹${spent.toInt()}",
                    color = Color.Red
                )
                Text(
                    "Remaining ₹${(limit - spent).toInt()}",
                    color = if (limit - spent < 0)
                        Color.Red
                    else
                        Color(0xFF2E7D32)
                )
            }
        }
    }
}

/* ---------------------------------------------------- */
/* ---------------- EDIT BUDGET DIALOG ---------------- */
/* ---------------------------------------------------- */

@Composable
fun EditBudgetDialog(
    title: String,
    currentValue: Double,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember { mutableStateOf(currentValue.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("Amount") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    value.toDoubleOrNull()?.let {
                        onSave(it)
                    }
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

/* ---------------------------------------------------- */
/* -------------------- BUDGET TIPS ------------------- */
/* ---------------------------------------------------- */

@Composable
fun BudgetTipsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Budget Tips", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("• Track expenses daily to avoid overspending")
            Text("• Divide monthly budget into weekly goals")
            Text("• Avoid impulse purchases")
            Text("• Review spending every weekend")
            Text("• Set alerts when 80% budget is used")
            Text("• Prefer digital payments for better tracking")
        }
    }
}
