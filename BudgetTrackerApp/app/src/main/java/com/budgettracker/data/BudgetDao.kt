package com.budgettracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    @Update
    suspend fun updateBudget(budget: Budget)

    @Query("SELECT * FROM budgets WHERE id = 1")
    fun getBudget(): LiveData<Budget?>

    @Query("SELECT * FROM budgets WHERE id = 1")
    suspend fun getBudgetSync(): Budget?
}
