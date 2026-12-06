package com.rongchengyishu.his.reminder

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rongchengyishu.his.HisApplication
import java.util.concurrent.TimeUnit

/** 每 6 小时检查一次，在本机时间 08:00-21:00 之间推送用药打卡提醒。 */
class MedicationReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val hour = java.time.LocalTime.now().hour
        if (hour !in 8..21) return Result.success()
        val context = applicationContext
        val notification = NotificationCompat.Builder(context, HisApplication.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("用药提醒")
            .setContentText("到点啦，打开「蓉城医枢」完成今日用药打卡。")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
        return Result.success()
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "medication-reminder"
    }
}

class ReminderScheduler(private val context: Context) {

    fun ensureScheduled() {
        val request = PeriodicWorkRequestBuilder<MedicationReminderWorker>(6, TimeUnit.HOURS)
            .setConstraints(Constraints.NONE)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "medication-reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
    }
}