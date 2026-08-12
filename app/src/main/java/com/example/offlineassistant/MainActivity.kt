package com.example.offlineassistant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.EditText
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val defaultBaseUrl = "http://10.0.2.2:8000"
    private lateinit var tts: TextToSpeech

    private val voiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult

        val spokenText = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()

        if (spokenText.isNotBlank()) {
            val promptInput = findViewById<EditText>(R.id.promptInput)
            val serverUrl = findViewById<EditText>(R.id.serverUrlInput)
            val status = findViewById<TextView>(R.id.statusText)

            promptInput.setText(spokenText)
            speakStatus("Heard: $spokenText")
            sendPrompt(serverUrl.text.toString(), spokenText, status)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val status = findViewById<TextView>(R.id.statusText)
        val serverUrl = findViewById<EditText>(R.id.serverUrlInput)
        val promptInput = findViewById<EditText>(R.id.promptInput)
        val btnVoice = findViewById<Button>(R.id.btnVoiceInput)
        val btnPerm = findViewById<Button>(R.id.btnPermissions)
        val btnStart = findViewById<Button>(R.id.btnStartAssistant)

        tts = TextToSpeech(this) { state ->
            if (state == TextToSpeech.SUCCESS) {
                tts.language = Locale.getDefault()
            }
        }

        serverUrl.setText(defaultBaseUrl)
        promptInput.setText("Hello, summarize the phone's next step.")

        btnVoice.setOnClickListener {
            startVoiceRecognition(status)
        }

        btnPerm.setOnClickListener {
            PermissionsHelper.requestAll(this)
        }

        btnStart.setOnClickListener {
            val prompt = promptInput.text.toString().ifBlank { "Hello" }
            sendPrompt(serverUrl.text.toString(), prompt, status)
        }
    }

    private fun sendPrompt(baseUrl: String, prompt: String, status: TextView) {
        val api = AssistantApi(baseUrl)
        status.text = "Sending request to server..."

        api.sendMessage(prompt) { result ->
            runOnUiThread {
                result.onSuccess { response ->
                    status.text = buildString {
                        append("Server reply: ")
                        append(response.reply)
                        response.model?.let { append("\nModel: ").append(it) }
                        response.latencyMs?.let { append("\nLatency: ").append(it).append(" ms") }
                    }
                    speakStatus(response.reply)
                }.onFailure { error ->
                    status.text = "Request failed: ${error.message}"
                    speakStatus("Request failed")
                }
            }
        }
    }

    private fun startVoiceRecognition(status: TextView) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your command")
        }

        runCatching {
            voiceLauncher.launch(intent)
        }.onFailure {
            status.text = "Voice input is not available on this device"
        }
    }

    private fun speakStatus(message: String) {
        if (::tts.isInitialized) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "assistant-response")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
