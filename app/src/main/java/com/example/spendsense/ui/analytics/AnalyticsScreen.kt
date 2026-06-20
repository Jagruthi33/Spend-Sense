package com.example.spendsense.ui.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.spendsense.ui.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: BudgetViewModel = viewModel()
) {

    val expenses by viewModel.expenses.collectAsState(initial = emptyList())
    val totalExpense = expenses.sumOf { it.amount }

    val categoryTotals = expenses
        .groupBy { it.category }
        .mapValues { it.value.sumOf { e -> e.amount } }

    val months = listOf(
        "January ", "February ", "March ",
        "April ", "May ", "June ",
        "July ", "August ", "September ",
        "October ", "November ", "December "
    )

    var selectedMonth by remember { mutableStateOf("December ") }
    var expanded by remember { mutableStateOf(false) }
    var showEditIncome by remember { mutableStateOf(false) }

    // ✅ Income from Room
    val monthlyIncome by viewModel
        .getMonthlyIncome(selectedMonth)
        .collectAsState(initial = 0.0)

    val totalBalance = monthlyIncome - totalExpense

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Analytics", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            /* ================= SUMMARY ================= */

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                /* -------- Monthly Income Card -------- */

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Monthly Income", color = Color.Gray)

                            IconButton(onClick = { showEditIncome = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Income"
                                )
                            }
                        }

                        Text(
                            text = "₹${monthlyIncome.toInt()}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            TextField(
                                value = selectedMonth,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                                },
                                modifier = Modifier.menuAnchor()
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                months.forEach { month ->
                                    DropdownMenuItem(
                                        text = { Text(month) },
                                        onClick = {
                                            selectedMonth = month
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                /* -------- Monthly Average -------- */

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Monthly Avg", color = Color.Gray)
                        Text(
                            "₹${(totalExpense / 30).toInt()}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2)
                        )
                    }
                }
            }

            /* -------- Expense & Balance -------- */

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SummaryCard(
                    title = "Total Expense",
                    value = "₹${totalExpense.toInt()}",
                    isExpense = true,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Total Balance",
                    value = "₹${totalBalance.toInt()}",
                    isExpense = false,
                    modifier = Modifier.weight(1f)
                )
            }

            /* ================= CATEGORY BARS ================= */

            Text("Category-wise Spending", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                categoryTotals.forEach { (category, amount) ->
                    CategoryBar(
                        label = category,
                        value = amount,
                        total = totalExpense,
                        color = categoryColor(category)
                    )
                }
            }

            /* ================= PIE CHART ================= */

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Category Distribution", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryPieChart(categoryTotals)
                }
            }

            /* ================= BAR CHART ================= */

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Category Comparison", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    MonthlyBarChart(categoryTotals)
                }
            }
        }
    }

    /* ================= EDIT INCOME DIALOG ================= */

    if (showEditIncome) {
        EditIncomeDialog(
            month = selectedMonth,
            currentIncome = monthlyIncome,
            onSave = { amount ->
                viewModel.saveMonthlyIncome(selectedMonth, amount)
                showEditIncome = false
            },
            onDismiss = { showEditIncome = false }
        )
    }
}

/* ================= CATEGORY BAR ================= */

@Composable
fun CategoryBar(
    label: String,
    value: Double,
    total: Double,
    color: Color
) {
    val progress = if (total == 0.0) 0f else (value / total).toFloat()

    Column(modifier = Modifier.padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text("₹${value.toInt()}")
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = progress,
            color = color,
            trackColor = color.copy(alpha = 0.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}

fun categoryColor(category: String): Color =
    when (category) {
        "Food" -> Color(0xFF9575CD)
        "Travel" -> Color(0xFF64B5F6)
        "Shopping" -> Color(0xFF673AB7)
        "Bills" -> Color(0xFFFFB74D)
        "Entertainment" -> Color(0xFF81C784)
        "Health" -> Color(0xFFE57373)
        else -> Color(0xFF90A4AE)
    }
