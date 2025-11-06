package com.budgettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val description: String,
    val date: Long = System.currentTimeMillis(),
    val isRecurring: Boolean = false,
    val recurringType: RecurringType? = null
)

enum class RecurringType {
    DAILY,
    WEEKLY,
    MONTHLY
}
