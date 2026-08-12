package com.example.offlineassistant

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MyNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // TODO: forward notifications to assistant
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // TODO
    }
}
