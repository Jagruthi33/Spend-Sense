package com.example.spendsense.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendsense.data.entity.BudgetEntity
import com.example.spendsense.data.entity.ExpenseEntity
import com.example.spendsense.data.entity.IncomeEntity
import com.example.spendsense.data.local.AppDatabase
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    /* ---------------- DATABASE ---------------- */

    private val database = AppDatabase.getDatabase(getApplication())
    private val expenseDao = database.expenseDao()
    private val incomeDao = database.incomeDao()

    /* ---------------- USER ---------------- */

    private val userId: String =
        FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val isUserAvailable = userId.isNotEmpty()

    /* ---------------- TOTAL SPENT ---------------- */

    val totalSpent: StateFlow<Double> =
        if (isUserAvailable) {
            expenseDao.getTotalSpent(userId)
                .map { it ?: 0.0 }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    0.0
                )
        } else {
            MutableStateFlow(0.0)
        }

    /* ---------------- EXPENSE LIST ---------------- */

    val expenses: StateFlow<List<ExpenseEntity>> =
        if (isUserAvailable) {
            expenseDao.getAllExpenses(userId)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    emptyList()
                )
        } else {
            MutableStateFlow(emptyList())
        }

    /* ================= MONTHLY INCOME ================= */

    fun getMonthlyIncome(month: String): Flow<Double> {
        if (!isUserAvailable) return flowOf(0.0)

        return incomeDao
            .getMonthlyIncome(userId, month)
            .map { it ?: 0.0 }
    }

    fun saveMonthlyIncome(month: String, amount: Double) {
        if (!isUserAvailable) return

        viewModelScope.launch {
            incomeDao.upsertIncome(
                IncomeEntity(
                    userId = userId,
                    month = month,
                    amount = amount
                )
            )
        }
    }

    /* ---------------- WEEKLY SPENT ---------------- */

    private val weekStartTime =
        System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)

    val weeklySpent: StateFlow<Double> =
        if (isUserAvailable) {
            expenseDao.getWeeklySpent(userId, weekStartTime)
                .map { it ?: 0.0 }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    0.0
                )
        } else {
            MutableStateFlow(0.0)
        }

    /* ---------------- BUDGET LIMITS ---------------- */

    val monthlyLimit: StateFlow<Double> =
        if (isUserAvailable) {
            expenseDao.getBudgetLimit(userId, "monthly")
                .map { it ?: 10_000.0 }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    10_000.0
                )
        } else {
            MutableStateFlow(10_000.0)
        }

    val weeklyLimit: StateFlow<Double> =
        if (isUserAvailable) {
            expenseDao.getBudgetLimit(userId, "weekly")
                .map { it ?: 2_500.0 }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    2_500.0
                )
        } else {
            MutableStateFlow(2_500.0)
        }

    /* ---------------- ADD / DELETE EXPENSE ---------------- */

    fun addExpense(amount: Double, category: String, note: String) {
        if (!isUserAvailable) return

        viewModelScope.launch {
            expenseDao.insertExpense(
                ExpenseEntity(
                    userId = userId,
                    amount = amount,
                    category = category,
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            expenseDao.deleteExpense(expense)
        }
    }

    fun clearAllHistory() {
        if (!isUserAvailable) return

        viewModelScope.launch {
            expenseDao.deleteAllExpenses(userId)
        }
    }

    /* ---------------- UPDATE BUDGET ---------------- */

    fun updateBudget(type: String, newLimit: Double) {
        if (!isUserAvailable) return

        viewModelScope.launch {
            expenseDao.upsertBudget(
                BudgetEntity(
                    type = type,
                    userId = userId,
                    amount = newLimit
                )
            )
        }
    }
}
