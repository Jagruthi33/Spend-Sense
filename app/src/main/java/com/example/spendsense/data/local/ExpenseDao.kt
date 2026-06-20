package com.example.spendsense.data.local

import androidx.room.*
import com.example.spendsense.data.entity.BudgetEntity
import com.example.spendsense.data.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // ---------- EXPENSES ----------

    @Insert
    suspend fun insertExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("SELECT SUM(amount) FROM expenses WHERE userId = :userId")
    fun getTotalSpent(userId: String): Flow<Double?>

    @Query(
        "SELECT SUM(amount) FROM expenses " +
                "WHERE userId = :userId AND timestamp >= :weekStart"
    )
    fun getWeeklySpent(
        userId: String,
        weekStart: Long
    ): Flow<Double?>


    // ---------- BUDGETS ----------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Query("SELECT amount FROM budgets WHERE userId = :userId AND type = :type")
    fun getBudgetLimit(userId: String, type: String): Flow<Double?>
    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY timestamp DESC")
    fun getAllExpenses(userId: String): Flow<List<ExpenseEntity>>

    @Query("DELETE FROM expenses WHERE userId = :userId")
    suspend fun deleteAllExpenses(userId: String)

}
