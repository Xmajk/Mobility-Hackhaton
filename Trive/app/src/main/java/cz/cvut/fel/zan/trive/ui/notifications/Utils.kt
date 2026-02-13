package cz.cvut.fel.zan.trive.ui.notifications

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import cz.cvut.fel.zan.trive.R

const val CHANNEL_ID = "playground_main_channel";
const val CHANNEL_NAME = "Playground main channel";

fun Context.showNotification(
    title: String,
    content: String,
) {
    val notification = NotificationCompat
        .Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.grade)
        .setContentTitle(title)
        .setContentText(content)
        .build();
    val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager;
    notificationManager.notify(1, notification);
}