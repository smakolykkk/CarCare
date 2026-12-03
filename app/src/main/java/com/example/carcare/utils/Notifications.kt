package com.example.carcare.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.carcare.MainActivity
import com.example.carcare.R
import com.example.carcare.data.entity.ReminderEntity

private const val CHANNEL_ID = "reminders"

fun createNotificationChannel(context: Context) {
    val channel = NotificationChannel(
        CHANNEL_ID,
        "Przypomnienia",
        NotificationManager.IMPORTANCE_DEFAULT
    )
    channel.description = "Przypomnienia o terminach związanych z pojazdem"
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(channel)
}

fun hasNotificationPermission(context: Context): Boolean {
    // before Android 13 no permission is needed
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    val result = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
    return result == PackageManager.PERMISSION_GRANTED
}

fun showReminderNotification(context: Context, reminder: ReminderEntity, vehicleName: String) {
    if (!hasNotificationPermission(context)) return

    val intent = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
        context, 0, intent, PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(reminder.title)
        .setContentText("$vehicleName • termin: ${formatDate(reminder.dueDate)}")
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    try {
        NotificationManagerCompat.from(context).notify(reminder.id.toInt(), notification)
    } catch (e: SecurityException) {
        // permission was turned off
    }
}
