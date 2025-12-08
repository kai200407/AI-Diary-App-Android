package com.example.journal.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.journal.data.local.preferences.SettingsManager
import java.util.Calendar

/**
 * 提醒接收器 - 接收定时提醒广播
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // 显示通知
        NotificationHelper.showReminderNotification(context)
    }
}

/**
 * 提醒管理器 - 管理定时提醒的设置和取消
 */
object ReminderManager {
    private const val REQUEST_CODE = 1001

    /**
     * 设置每日提醒
     */
    fun setDailyReminder(context: Context, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 设置提醒时间
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // 如果设置的时间已经过了，设置为明天
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // 设置重复提醒
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )

        // 保存设置
        SettingsManager.setReminderEnabled(context, true)
        SettingsManager.saveReminderTime(context, hour, minute)
    }

    /**
     * 取消提醒
     */
    fun cancelReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        SettingsManager.setReminderEnabled(context, false)
    }

    /**
     * 检查提醒是否已设置
     */
    fun isReminderSet(context: Context): Boolean {
        return SettingsManager.isReminderEnabled(context)
    }

    /**
     * 重新设置提醒（用于设备重启后恢复提醒）
     */
    fun rescheduleReminder(context: Context) {
        if (isReminderSet(context)) {
            val hour = SettingsManager.getReminderHour(context)
            val minute = SettingsManager.getReminderMinute(context)
            setDailyReminder(context, hour, minute)
        }
    }
}

/**
 * 设备启动接收器 - 用于设备重启后恢复提醒
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderManager.rescheduleReminder(context)
        }
    }
}
