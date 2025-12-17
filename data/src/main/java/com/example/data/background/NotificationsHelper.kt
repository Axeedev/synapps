package com.example.data.background

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import com.example.domain.entities.Card
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class NotificationsHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    private val notificationManager = context.getSystemService<NotificationManager>()

    init {
//        createNotificationChannel()
    }

//    private fun createNotificationChannel() {
//        val notificationChannel = NotificationChannel(
//            CHANNEL_NEW_CARDS_ID,
////            context.getString(R.string.new_cards),
////            NotificationManager.IMPORTANCE_DEFAULT
//        )
//        notificationManager?.createNotificationChannel(notificationChannel)
//    }

    fun showNewCardsNotification(cards: List<Card>){
//        val intent = Intent(context, MainActivity::class.java).apply {
//            Intent.setFlags = Intent.FLAG_ACTIVITY_SINGLE_TOP
//        }
//        val pendingIntent = PendingIntent.getActivity(
//            context,
//            PENDING_INTENT_RC,
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//        val notification = NotificationCompat.Builder(context,  CHANNEL_NEW_CARDS_ID)
//            .setSmallIcon(R.drawable.book)
//            .setContentTitle(context.getString(R.string.new_cards_were_downloaded))
////            .setContentIntent(pendingIntent)
//            .setAutoCancel(true)
//            .setContentText(context.getString(R.string.book_with_cards_has_been_added, cards.size))
//            .build()
//        notificationManager?.notify(NOTIFICATION_ID, notification)
    }


    companion object {
        private const val CHANNEL_NEW_CARDS_ID = "new_cards"
        private const val NOTIFICATION_ID = 1
        private const val PENDING_INTENT_RC = 1
    }

}