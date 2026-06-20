package com.example.spendsense.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.spendsense.data.entity.BudgetEntity
import com.example.spendsense.data.entity.ExpenseEntity
import com.example.spendsense.data.entity.IncomeEntity

@Database(
    entities = [
        ExpenseEntity::class,
        BudgetEntity::class,
        IncomeEntity::class   // ✅ THIS WAS MISSING
    ],
    version = 2,              // ⬅️ INCREMENT VERSION
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun incomeDao(): IncomeDao   // ✅ ADD THIS

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spendsense_db"
                )
                    .fallbackToDestructiveMigration() // IMPORTANT
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
