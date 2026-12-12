package com.example.luxeglow.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestockNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun ensureChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Restock Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when cosmetic inventory drops below restock threshold"
        }
        manager.createNotificationChannel(channel)
    }

    fun showRestockNotification(
        productId: String,
        productName: String,
        currentStock: Int,
        threshold: Int
    ) {
        ensureChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val statusText = if (currentStock <= 0) {
            "OUT OF STOCK! Reorder immediately."
        } else {
            "Low stock: $currentStock left (threshold: $threshold)."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Restock Needed: $productName")
            .setContentText(statusText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(productId.hashCode(), notification)
    }

    companion object {
        const val CHANNEL_ID = "luxeglow_restock_alerts"
    }
}
