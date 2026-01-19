package com.example.wpheadphonetts

import android.app.Notification
import android.speech.tts.TextToSpeech
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import java.util.*

class WpReaderService : NotificationListenerService() {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private var lastMessage: String? = null

    override fun onCreate() {
        super.onCreate()

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.language = Locale("tr", "TR")
                ttsReady = true
                Log.d("WpHeadPhoneTts", "TTS hazır")
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (!AppState.readerEnabled) return
        if (sbn == null) return
        if (sbn.packageName != "com.whatsapp") return
        if (!BluetoothHelper.isHeadsetConnected(this)) return
        if (!ttsReady) return

        val extras = sbn.notification.extras

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

        val msg =
            extras.getCharSequence(Notification.EXTRA_TEXT)
                ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: return

        val sender = when {
            subText != null -> subText
            title != null -> title
            else -> "Bilinmeyen kişi"
        }

        if(sender == "WhatsApp")
            return

        val messageText = "$sender mesaj gönderdi. ${msg}"

        if (messageText == lastMessage) return
        lastMessage = messageText

        tts.speak(
            messageText,
            TextToSpeech.QUEUE_ADD,
            null,
            UUID.randomUUID().toString()
        )

        Log.d("WpHeadPhoneTts", "Okunan: $messageText")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::tts.isInitialized) {
            tts.shutdown()
        }
    }
}