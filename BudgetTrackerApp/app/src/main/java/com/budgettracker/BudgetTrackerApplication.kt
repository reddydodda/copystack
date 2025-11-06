package com.budgettracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.*
import com.budgettracker.worker.BudgetCheckWorker
import java.util.concurrent.TimeUnit

class BudgetTrackerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Create notification channel
        createNotificationChannel()

        // Schedule periodic budget check
        scheduleBudgetCheck()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Budget Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for budget tracking and alerts"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleBudgetCheck() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val budgetCheckRequest = PeriodicWorkRequestBuilder<BudgetCheckWorker>(
            6, TimeUnit.HOURS // Check budget every 6 hours
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.MINUTES) // Start after 1 minute
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "BudgetCheck",
            ExistingPeriodicWorkPolicy.KEEP,
            budgetCheckRequest
        )
    }

    companion object {
        const val CHANNEL_ID = "budget_tracker_channel"
    }
}
