package cz.cvut.fel.zan.trive

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import cz.cvut.fel.zan.trive.ui.notifications.CHANNEL_ID
import cz.cvut.fel.zan.trive.ui.notifications.CHANNEL_NAME

class TriveApp: Application() {
    override fun onCreate(){
        super.onCreate();
        AppContainer.init(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager;
            val mainChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(mainChannel);
        }
    }
}