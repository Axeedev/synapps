package com.example.impl.background

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class NotificationsHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    private val notificationManager = context.getSystemService<NotificationManager>()

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val notificationChannel = NotificationChannel(
            CHANNEL_NEW_CARDS_ID,
            "Cards of book",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        notificationManager?.createNotificationChannel(notificationChannel)

    }

    fun showNewCardsNotification(cardsSize: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_NEW_CARDS_ID)
            .setSmallIcon(com.example.presentation.R.drawable.book)
            .setContentTitle("Книга загружена")
            .setAutoCancel(true)
            .setContentText(
               "Загружено карточек: $cardsSize"
            )
            .build()
        notificationManager?.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_NEW_CARDS_ID = "new_cards"
        private const val NOTIFICATION_ID = 1
        private const val PENDING_INTENT_RC = 1

    }

}