package com.budgettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey
    val id: Int = 1, // Single budget entry
    val dailyLimit: Double,
    val weeklyLimit: Double,
    val monthlyLimit: Double,
    val currency: String = "USD",
    val notificationsEnabled: Boolean = true,
    val warningThreshold: Double = 0.8 // Alert at 80% of budget
)
