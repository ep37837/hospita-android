package com.rongchengyishu.his.data.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.rongchengyishu.his.MainActivity
import com.rongchengyishu.his.R
import com.rongchengyishu.his.data.model.MedicationPlan
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** 一次待弹出的用药提醒。 */
data class MedicationAlert(val title: String, val body: String)

/**
 * 用药提醒：到点后在通知栏弹出通知，App 在前台时同时弹对话框。
 * 演示数据里没有精确到分钟的服药时刻，因此按「一天几次」折算成固定时间点：
 * 1 次 → 08:00；2 次 → 08:00 / 20:00；3 次 → 08:00 / 14:00 / 20:00。
 */
object MedicationReminder {
    private const val CHANNEL_ID = "medication_reminder"
    private const val CHANNEL_NAME = "用药提醒"

    /** App 前台时观察它来弹对话框；处理完置空。 */
    val alert = mutableStateOf<MedicationAlert?>(null)

    fun slotsFor(timesPerDay: Int): List<LocalTime> = when {
        timesPerDay <= 1 -> listOf(LocalTime.of(8, 0))
        timesPerDay == 2 -> listOf(LocalTime.of(8, 0), LocalTime.of(20, 0))
        timesPerDay == 3 -> listOf(LocalTime.of(8, 0), LocalTime.of(12, 0), LocalTime.of(19, 0))
        else -> listOf(LocalTime.of(7, 0), LocalTime.of(8, 0), LocalTime.of(12, 30), LocalTime.of(19, 30))
    }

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
                    description = "到点提醒按时服药"
                    enableVibration(true)
                },
            )
        }
    }

    /** 按当前用药计划把所有未来的提醒点挂到 AlarmManager 上。重复调用是幂等的。 */
    fun schedule(context: Context, plans: List<MedicationPlan>) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        plans.forEach { plan ->
            slotsFor(plan.timesPerDay).forEachIndexed { index, slot ->
                val at = LocalDate.now().atTime(slot).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                if (at <= now) return@forEachIndexed
                val pi = alarmPendingIntent(context, plan, index)
                if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
                }
            }
        }
    }

    private fun alarmPendingIntent(context: Context, plan: MedicationPlan, slot: Int): PendingIntent {
        val intent = Intent(context, MedicationAlarmReceiver::class.java).apply {
            putExtra("drug", plan.name)
            putExtra("dosage", plan.dosage)
            putExtra("remark", plan.remark)
        }
        val code = (plan.id.hashCode() * 31 + slot).let { it and 0x7FFFFFFF }
        return PendingIntent.getBroadcast(
            context, code, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** 立即弹一次提醒：发系统通知，并把内容交给前台对话框。 */
    fun notifyNow(context: Context, plan: MedicationPlan, automatic: Boolean = false) {
        ensureChannel(context)
        val title = if (automatic) "用药提醒" else "用药提醒（演示）"
        val body = "${plan.name} · ${plan.dosage}，到点啦，记得打卡。"
        alert.value = MedicationAlert(title, body)

        if (!canNotify(context)) return
        val open = Intent(context, MainActivity::class.java).apply {
            putExtra("target", "medication")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context, plan.id.hashCode(),
            open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n${plan.remark}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()
        context.getSystemService(NotificationManager::class.java)
            ?.notify(plan.id.hashCode(), notification)
    }
}

/** AlarmManager 到点后的广播接收器：发通知 + 通知前台弹框。 */
class MedicationAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val plan = MedicationPlan(
            id = "alarm-${intent.getStringExtra("drug")}",
            name = intent.getStringExtra("drug") ?: "用药",
            dosage = intent.getStringExtra("dosage") ?: "按医嘱剂量",
            timesPerDay = 1,
            remark = intent.getStringExtra("remark").orEmpty().ifBlank { "药房已配药，请按医嘱服用" },
        )
        MedicationReminder.notifyNow(context, plan, automatic = true)
    }
}