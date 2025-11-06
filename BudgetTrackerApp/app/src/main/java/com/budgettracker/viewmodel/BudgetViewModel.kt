package com.budgettracker.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.budgettracker.data.Budget
import com.budgettracker.data.BudgetDatabase
import com.budgettracker.data.Expense
import com.budgettracker.repository.BudgetRepository
import kotlinx.coroutines.launch

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BudgetRepository
    val allExpenses: LiveData<List<Expense>>
    val budget: LiveData<Budget?>
    val allCategories: LiveData<List<String>>

    // Spending LiveData
    private val _dailySpending = MutableLiveData<Double>()
    val dailySpending: LiveData<Double> = _dailySpending

    private val _weeklySpending = MutableLiveData<Double>()
    val weeklySpending: LiveData<Double> = _weeklySpending

    private val _monthlySpending = MutableLiveData<Double>()
    val monthlySpending: LiveData<Double> = _monthlySpending

    // Budget status
    private val _budgetStatus = MutableLiveData<BudgetStatus>()
    val budgetStatus: LiveData<BudgetStatus> = _budgetStatus

    init {
        val database = BudgetDatabase.getDatabase(application)
        repository = BudgetRepository(database.expenseDao(), database.budgetDao())
        allExpenses = repository.allExpenses
        budget = repository.budget
        allCategories = repository.allCategories

        // Initialize with default budget if none exists
        viewModelScope.launch {
            if (repository.getBudgetSync() == null) {
                repository.insertOrUpdateBudget(
                    Budget(
                        dailyLimit = 50.0,
                        weeklyLimit = 300.0,
                        monthlyLimit = 1200.0
                    )
                )
            }
            refreshSpendingData()
        }
    }

    fun insertExpense(expense: Expense) = viewModelScope.launch {
        repository.insertExpense(expense)
        refreshSpendingData()
    }

    fun updateExpense(expense: Expense) = viewModelScope.launch {
        repository.updateExpense(expense)
        refreshSpendingData()
    }

    fun deleteExpense(expense: Expense) = viewModelScope.launch {
        repository.deleteExpense(expense)
        refreshSpendingData()
    }

    fun updateBudget(budget: Budget) = viewModelScope.launch {
        repository.insertOrUpdateBudget(budget)
        refreshSpendingData()
    }

    fun refreshSpendingData() = viewModelScope.launch {
        _dailySpending.value = repository.getDailySpending()
        _weeklySpending.value = repository.getWeeklySpending()
        _monthlySpending.value = repository.getMonthlySpending()

        // Calculate budget status
        budget.value?.let { currentBudget ->
            val daily = _dailySpending.value ?: 0.0
            val weekly = _weeklySpending.value ?: 0.0
            val monthly = _monthlySpending.value ?: 0.0

            val dailyPercentage = (daily / currentBudget.dailyLimit) * 100
            val weeklyPercentage = (weekly / currentBudget.weeklyLimit) * 100
            val monthlyPercentage = (monthly / currentBudget.monthlyLimit) * 100

            _budgetStatus.value = BudgetStatus(
                dailyPercentage = dailyPercentage,
                weeklyPercentage = weeklyPercentage,
                monthlyPercentage = monthlyPercentage,
                isOverDailyBudget = daily > currentBudget.dailyLimit,
                isOverWeeklyBudget = weekly > currentBudget.weeklyLimit,
                isOverMonthlyBudget = monthly > currentBudget.monthlyLimit
            )
        }
    }

    data class BudgetStatus(
        val dailyPercentage: Double,
        val weeklyPercentage: Double,
        val monthlyPercentage: Double,
        val isOverDailyBudget: Boolean,
        val isOverWeeklyBudget: Boolean,
        val isOverMonthlyBudget: Boolean
    )
}
