package com.liftlog.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires on workout days (and after a reboot, to set the alarm again). */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) Reminders.notifyNow(context)
        Reminders.schedule(context)
    }
}
