package com.rongchengyishu.his

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

class HisApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannel()
        container.reminderScheduler.ensureScheduled()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "用药提醒",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "按处方时间提醒服药打卡"
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "medication_reminder"
    }
}

/** 轻量手动依赖注入（避免为课程项目引入 Hilt 的编译开销）。 */
class AppContainer(context: Context) {
    val store = com.rongchengyishu.his.data.local.AppStore(context)
    val repository = com.rongchengyishu.his.data.HisRepository(store, BuildConfig.DEFAULT_BASE_URL)
    val reminderScheduler = com.rongchengyishu.his.reminder.ReminderScheduler(context)
}