package com.example.data.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BackgroundReaderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        onActionReceived?.invoke(action)
    }

    companion object {
        const val ACTION_PREVIOUS = "com.example.reader.ACTION_PREVIOUS"
        const val ACTION_PLAY_PAUSE = "com.example.reader.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.reader.ACTION_NEXT"
        const val ACTION_STOP = "com.example.reader.ACTION_STOP"

        @Volatile
        var onActionReceived: ((String) -> Unit)? = null
    }
}
