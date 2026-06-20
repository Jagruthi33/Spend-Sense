package com.example.spendsense.data.local

import androidx.room.*
import com.example.spendsense.data.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {

    @Query("""
        SELECT amount FROM income
        WHERE userId = :userId AND month = :month
        LIMIT 1
    """)
    fun getMonthlyIncome(
        userId: String,
        month: String
    ): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncome(income: IncomeEntity)
}
