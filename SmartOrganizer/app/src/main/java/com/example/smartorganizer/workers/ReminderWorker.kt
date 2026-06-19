package com.example.smartorganizer.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartorganizer.data.local.PaymentDao
import com.example.smartorganizer.data.local.TaskDao
import com.example.smartorganizer.notifications.ReminderNotificationManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val taskDao: TaskDao,
    private val paymentDao: PaymentDao,
    private val notificationManager: ReminderNotificationManager
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        try {
            val currentTime = System.currentTimeMillis()
            val oneDayInMillis = 24 * 60 * 60 * 1000L

            // Check payments due in the next 24 hours
            val upcomingPayments = paymentDao.getUpcomingPayments().first()
            for (payment in upcomingPayments) {
                if (payment.dueDateMillis in currentTime..(currentTime + oneDayInMillis)) {
                    notificationManager.showNotification(
                        id = payment.id,
                        title = "Payment Due Soon",
                        message = "${payment.title} of $${payment.amount} is due."
                    )
                }
            }

            // Check active tasks due in the next 24 hours
            val activeTasks = taskDao.getActiveTasks().first()
            for (task in activeTasks) {
                val dueDate = task.dueDateMillis
                if (dueDate != null && dueDate in currentTime..(currentTime + oneDayInMillis)) {
                    notificationManager.showNotification(
                        id = task.id + 10000, // Offset to avoid ID collision
                        title = "Task Due Soon",
                        message = task.title
                    )
                }
            }

            return Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.retry()
        }
    }
}
