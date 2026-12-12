package com.example.luxeglow.data.remote.firebase

import com.example.luxeglow.data.notification.RestockNotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Receives Firebase Cloud Messaging (FCM) push notifications from your backend
 * when inventory drops low across any store terminal.
 */
@AndroidEntryPoint
class RestockMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var notificationHelper: RestockNotificationHelper

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val productId = data["productId"] ?: return
        val productName = data["productName"] ?: message.notification?.title ?: "Cosmetic SKU"
        val currentStock = data["currentStock"]?.toIntOrNull() ?: 0
        val threshold = data["threshold"]?.toIntOrNull() ?: 5

        notificationHelper.showRestockNotification(
            productId = productId,
            productName = productName,
            currentStock = currentStock,
            threshold = threshold
        )
    }
}
