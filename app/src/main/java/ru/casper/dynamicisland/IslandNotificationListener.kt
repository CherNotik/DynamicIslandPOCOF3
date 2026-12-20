package ru.casper.dynamicisland

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification

class IslandNotificationListener : NotificationListenerService() {
    companion object { @Volatile var callback: ((String, String) -> Unit)? = null }
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        val e = n.extras
        val category = n.category
        val pkg = sbn.packageName.substringAfterLast('.')
        val title = e.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.take(60) ?: pkg
        val text = e.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.take(100) ?: "Новое уведомление"
        if (category == Notification.CATEGORY_CALL) callback?.invoke("☎ Вызов", "$title • $text")
        else if (category == Notification.CATEGORY_TRANSPORT || n.extras.containsKey(Notification.EXTRA_MEDIA_SESSION)) {
            callback?.invoke("♫ $title", text)
        } else callback?.invoke("● $title", text)
    }
}
