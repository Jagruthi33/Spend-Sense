package com.example.spendsense.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "income")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: String,   // ✅ REQUIRED
    val month: String,    // e.g. "December"
    val amount: Double
)
