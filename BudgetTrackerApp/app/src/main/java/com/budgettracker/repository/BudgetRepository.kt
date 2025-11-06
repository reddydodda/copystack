package com.budgettracker.repository

import androidx.lifecycle.LiveData
import com.budgettracker.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class BudgetRepository(
    private val expenseDao: ExpenseDao,
    private val budgetDao: BudgetDao
) {
    // Expense operations
    val allExpenses: LiveData<List<Expense>> = expenseDao.getAllExpenses()
    val allCategories: LiveData<List<String>> = expenseDao.getAllCategories()

    suspend fun insertExpense(expense: Expense) = withContext(Dispatchers.IO) {
        expenseDao.insertExpense(expense)
    }

    suspend fun updateExpense(expense: Expense) = withContext(Dispatchers.IO) {
        expenseDao.updateExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) = withContext(Dispatchers.IO) {
        expenseDao.deleteExpense(expense)
    }

    fun getExpensesByCategory(category: String): LiveData<List<Expense>> {
        return expenseDao.getExpensesByCategory(category)
    }

    // Budget operations
    val budget: LiveData<Budget?> = budgetDao.getBudget()

    suspend fun insertOrUpdateBudget(budget: Budget) = withContext(Dispatchers.IO) {
        budgetDao.insertBudget(budget)
    }

    suspend fun getBudgetSync(): Budget? = withContext(Dispatchers.IO) {
        budgetDao.getBudgetSync()
    }

    // Spending calculations
    suspend fun getDailySpending(): Double = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        val endOfDay = startOfDay + 24 * 60 * 60 * 1000
        expenseDao.getTotalSpentInRange(startOfDay, endOfDay) ?: 0.0
    }

    suspend fun getWeeklySpending(): Double = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis
        val endOfWeek = startOfWeek + 7 * 24 * 60 * 60 * 1000
        expenseDao.getTotalSpentInRange(startOfWeek, endOfWeek) ?: 0.0
    }

    suspend fun getMonthlySpending(): Double = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis
        calendar.add(Calendar.MONTH, 1)
        val endOfMonth = calendar.timeInMillis
        expenseDao.getTotalSpentInRange(startOfMonth, endOfMonth) ?: 0.0
    }
}
