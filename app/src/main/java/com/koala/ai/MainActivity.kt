package com.koala.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var answer: TextView
    private lateinit var ai: AiRouter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ai = AiRouter(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 52, 28, 24)
            setBackgroundColor(0xFF07111B.toInt())
        }
        fun label(text: String, size: Float, color: Int) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
        }
        root.addView(label("KOALA AI", 30f, 0xFF4DE1F0.toInt()))
        status = label("Your Android AI assistant", 16f, 0xFFE5F5FA.toInt())
        root.addView(status)
        input = EditText(this).apply {
            hint = "Ask Koala or type a command"
            setHintTextColor(0xFF8AA4B3.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }
        root.addView(input)
        val row = LinearLayout(this)
        val listen = Button(this).apply { text = "🎙 Speak"; setOnClickListener { listenOnce() } }
        val send = Button(this).apply { text = "Ask AI"; setOnClickListener { submit(input.text.toString()) } }
        row.addView(listen); row.addView(send); root.addView(row)
        answer = label("Koala is ready.", 16f, 0xFFFFFFFF.toInt())
        root.addView(answer)
        val start = Button(this).apply {
            text = "Enable wake-word service"
            setOnClickListener {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS), 22)
                } else {
                    status.text = "Wake-word service is a scaffold; detector model must be configured."
                    Toast.makeText(this@MainActivity, "Wake-word model setup is still required.", Toast.LENGTH_LONG).show()
                }
            }
        }
        root.addView(start)
        setContentView(root)
    }

    private fun listenOnce() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 23)
            status.text = "Allow microphone permission, then tap Speak again."
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "No Android speech recognition service available."; return
        }
        val sr = SpeechRecognizer.createSpeechRecognizer(this)
        status.text = "Listening…"
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "Listening…" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "Processing…" }
            override fun onError(error: Int) { status.text = "Speech recognition error: $error"; sr.destroy() }
            override fun onResults(results: Bundle?) {
                val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                input.setText(phrase); submit(phrase); sr.destroy()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        sr.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, Locale.getDefault().toLanguageTag())
        })
    }

    private fun submit(text: String) {
        if (text.isBlank()) return
        val normalized = text.lowercase()
        if ((normalized.contains("call ") || normalized.contains("कॉल ")) &&
            checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_CONTACTS), 24)
            answer.text = "Allow Contacts permission, then repeat the call command."
            return
        }
        val command = AndroidCommandRouter(this).handle(text)
        if (command != null) {
            answer.text = command
            KoalaTts.speak(this, command)
        } else {
            answer.text = "Thinking…"
            Thread {
                val response = ai.ask(text)
                runOnUiThread { answer.text = response; KoalaTts.speak(this, response) }
            }.start()
        }
    }
}
