package com.example.spendsense.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendsense.data.AnalyticsRepository
import com.example.spendsense.model.Transaction
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AnalyticsViewModel : ViewModel() {

    private val repo = AnalyticsRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    init {
        auth.currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                repo.getTransactions(uid).collect {
                    _transactions.value = it
                }
            }
        }
    }

    fun totalExpense(): Double =
        _transactions.value.sumOf { it.amount }

    fun categorySummary(): Map<String, Double> =
        _transactions.value.groupBy { it.category }
            .mapValues { it.value.sumOf { tx -> tx.amount } }
}
