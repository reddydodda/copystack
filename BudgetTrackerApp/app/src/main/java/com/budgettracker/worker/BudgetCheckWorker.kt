package com.budgettracker.worker

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.budgettracker.BudgetTrackerApplication
import com.budgettracker.R
import com.budgettracker.data.BudgetDatabase
import com.budgettracker.repository.BudgetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BudgetCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val database = BudgetDatabase.getDatabase(applicationContext)
            val repository = BudgetRepository(database.expenseDao(), database.budgetDao())

            val budget = repository.getBudgetSync() ?: return@withContext Result.success()

            if (!budget.notificationsEnabled) {
                return@withContext Result.success()
            }

            val dailySpending = repository.getDailySpending()
            val weeklySpending = repository.getWeeklySpending()
            val monthlySpending = repository.getMonthlySpending()

            // Check daily budget
            checkAndNotify(
                "Daily",
                dailySpending,
                budget.dailyLimit,
                budget.warningThreshold
            )

            // Check weekly budget
            checkAndNotify(
                "Weekly",
                weeklySpending,
                budget.weeklyLimit,
                budget.warningThreshold
            )

            // Check monthly budget
            checkAndNotify(
                "Monthly",
                monthlySpending,
                budget.monthlyLimit,
                budget.warningThreshold
            )

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun checkAndNotify(
        period: String,
        spent: Double,
        limit: Double,
        warningThreshold: Double
    ) {
        val percentage = (spent / limit)

        when {
            spent > limit -> {
                // Budget exceeded
                sendNotification(
                    "$period Budget Exceeded!",
                    "You've spent $${String.format("%.2f", spent)} of your $${String.format("%.2f", limit)} $period budget.",
                    period.hashCode()
                )
            }
            percentage >= warningThreshold -> {
                // Warning threshold reached
                val percentageInt = (percentage * 100).toInt()
                sendNotification(
                    "$period Budget Warning",
                    "You've used $percentageInt% of your $period budget ($${String.format("%.2f", spent)} of $${String.format("%.2f", limit)}).",
                    period.hashCode()
                )
            }
        }
    }

    private fun sendNotification(title: String, message: String, notificationId: Int) {
        val notification = NotificationCompat.Builder(applicationContext, BudgetTrackerApplication.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
