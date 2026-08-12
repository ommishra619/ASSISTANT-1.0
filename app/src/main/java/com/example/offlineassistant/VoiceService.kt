package com.example.offlineassistant

import android.app.Service
import android.content.Intent
import android.os.IBinder

class VoiceService : Service() {
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    // Placeholder: integrate offline ASR (Vosk/Whisper) and TTS here.
}
