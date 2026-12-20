package com.liftlog.app

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/** Stores the reminder settings and schedules the next workout-day notification. */
object Reminders {
    private const val CHANNEL = "workout_reminder"

    private fun prefs(c: Context) = c.getSharedPreferences("reminder", Context.MODE_PRIVATE)

    fun isOn(c: Context) = prefs(c).getBoolean("on", false)

    /** Days use Calendar numbering: 1 = Sunday ... 7 = Saturday. */
    private fun days(c: Context): Set<Int> =
        (prefs(c).getString("days", "2,4,6") ?: "").split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()

    fun toJson(c: Context): String {
        val p = prefs(c)
        return JSONObject()
            .put("on", p.getBoolean("on", false))
            .put("days", JSONArray(days(c).toList()))
            .put("h", p.getInt("h", 18))
            .put("m", p.getInt("m", 0))
            .toString()
    }

    fun save(c: Context, json: String) {
        val o = JSONObject(json)
        val arr = o.getJSONArray("days")
        val d = (0 until arr.length()).map { arr.getInt(it) }.filter { it in 1..7 }
        prefs(c).edit()
            .putBoolean("on", o.optBoolean("on", false))
            .putString("days", d.joinToString(","))
            .putInt("h", o.optInt("h", 18).coerceIn(0, 23))
            .putInt("m", o.optInt("m", 0).coerceIn(0, 59))
            .apply()
    }

    private fun alarmIntent(c: Context): PendingIntent =
        PendingIntent.getBroadcast(c, 0, Intent(c, ReminderReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    fun schedule(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        val pi = alarmIntent(c)
        am.cancel(pi)
        val d = days(c)
        if (!isOn(c) || d.isEmpty()) return

        val p = prefs(c)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, p.getInt("h", 18))
            set(Calendar.MINUTE, p.getInt("m", 0))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        var guard = 0
        while (guard < 8 && (cal.timeInMillis <= System.currentTimeMillis() || cal.get(Calendar.DAY_OF_WEEK) !in d)) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        // Inexact but battery-friendly; may arrive a few minutes late.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }

    fun notifyNow(c: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Workout reminders", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val open = PendingIntent.getActivity(c, 1,
            Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = Notification.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_lift)
            .setContentTitle("Workout day")
            .setContentText("What did you lift today? Tap to log your sets.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        nm.notify(1, n)
    }
}
