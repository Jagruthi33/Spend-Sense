package com.example.spendsense.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val type: String, // "monthly" or "weekly"
    val userId: String,
    val amount: Double
)
