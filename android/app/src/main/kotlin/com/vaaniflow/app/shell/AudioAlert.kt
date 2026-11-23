package com.vaaniflow.app.shell

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.vaaniflow.app.DialerActivity
import com.vaaniflow.app.R

/**
 * Tells the owner when the call-audio helper is down after setup (usually: the phone restarted
 * and couldn't start it without Wi-Fi). Calls ring normally meanwhile; the alert goes away as soon
 * as the helper runs again, e.g. when the phone joins any Wi-Fi.
 */
internal object AudioAlert {
    private const val CHANNEL_ID = "audio_alert"
    private const val NOTIFICATION_ID = 7003

    fun update(context: Context, result: ShellLauncher.Result) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val text = when (result) {
            ShellLauncher.Result.Running, ShellLauncher.Result.PairingRequired -> return nm.cancel(NOTIFICATION_ID)
            ShellLauncher.Result.NeedsWifi -> "Connect to any Wi-Fi for a moment (a hotspot works too). Until then calls ring normally."
            is ShellLauncher.Result.Failed -> "Open VaaniFlow to start it again. Until then calls ring normally."
        }
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "AI call audio", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "When the AI can't take calls until the phone joins Wi-Fi once."
            },
        )
        val open = PendingIntent.getActivity(
            context, 4,
            Intent(context, DialerActivity::class.java).putExtra(DialerActivity.EXTRA_TAB, "assistant").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_vaaniflow)
            .setColor(context.getColor(R.color.brand))
            .setContentTitle("VaaniFlow AI is paused")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .build()
        runCatching { nm.notify(NOTIFICATION_ID, notification) }
    }
}
