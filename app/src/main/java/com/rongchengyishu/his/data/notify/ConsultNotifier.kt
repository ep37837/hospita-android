package com.rongchengyishu.his.data.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.rongchengyishu.his.MainActivity
import com.rongchengyishu.his.R

/**
 * 在线咨询消息的系统通知：对方发来消息且当前不在这个会话页时，弹通知栏提醒。
 * 点通知直接落到对应会话（MainActivity 读取 target 额外参数）。
 */
object ConsultNotifier {
    private const val CHANNEL_ID = "consult_message"
    private const val CHANNEL_NAME = "咨询消息"
    private const val BASE_ID = 4200

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "医生回复或患者追问时提醒"
                    enableVibration(true)
                },
            )
        }
    }

    /** 每个会话固定一条通知，后来的消息覆盖前一条，避免刷屏。 */
    fun show(context: Context, sessionId: Int, title: String, body: String, unreadTotal: Int) {
        if (sessionId <= 0 || body.isBlank()) return
        ensureChannel(context)
        if (!canNotify(context)) return

        val open = Intent(context, MainActivity::class.java).apply {
            putExtra("target", "consult/$sessionId")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context, BASE_ID + sessionId,
            open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setNumber(unreadTotal)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        context.getSystemService(NotificationManager::class.java)
            ?.notify(BASE_ID + sessionId, notification)
    }

    /** 进入会话或全部已读后，撤掉对应通知。 */
    fun cancel(context: Context, sessionId: Int) {
        context.getSystemService(NotificationManager::class.java)?.cancel(BASE_ID + sessionId)
    }
}
