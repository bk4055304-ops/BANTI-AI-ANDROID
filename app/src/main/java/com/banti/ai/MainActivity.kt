
package com.banti.ai

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var chatArea: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var tts: TextToSpeech
    private var speechRecognizer: SpeechRecognizer? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private var mode = "normal"
    private val userId = "banti-android-001"

    private val workerUrl =
        "https://banti-ai-brain.bk4055304.workers.dev/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        window.statusBarColor = Color.rgb(12, 14, 25)
        window.navigationBarColor = Color.rgb(12, 14, 25)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.rgb(12, 14, 25))
        }

        val header = TextView(this).apply {
            text = "✦ BANTI AI"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 20)
        }

        val modeButton = Button(this).apply {
            text = "Mode: NORMAL"
            setOnClickListener {
                mode = if (mode == "normal") "love" else "normal"
                text = if (mode == "love") "Mode: LOVE ❤️"
                else "Mode: NORMAL"
            }
        }

        chatArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8, 15, 8, 15)
        }

        val scroll = ScrollView(this).apply {
            addView(chatArea)
            isFillViewport = true
        }

        addMessage("BANTI AI: Hello! I'm BANTI AI. How can I help you?")

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        messageInput = EditText(this).apply {
            hint = "Message BANTI AI..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(35, 39, 56))
        }

        val mic = Button(this).apply {
            text = "🎙"
            setOnClickListener { startVoiceInput() }
        }

        val send = Button(this).apply {
            text = "Send"
            setOnClickListener { sendMessage() }
        }

        bottom.addView(messageInput,
            LinearLayout.LayoutParams(0, 58, 1f))
        bottom.addView(mic)
        bottom.addView(send)

        main.addView(header)
        main.addView(modeButton)
        main.addView(scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        main.addView(bottom)

        setContentView(main)
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()
        if (message.isEmpty()) return

        addMessage("You: $message")
        messageInput.text.clear()
        addMessage("BANTI AI: Thinking...")

        executor.execute {
            var connection: HttpURLConnection? = null

            try {
                connection = URL(workerUrl).openConnection()
                    as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )

                val request = JSONObject().apply {
                    put("userId", userId)
                    put("message", message)
                    put("mode", mode)
                }

                connection.outputStream.use {
                    it.write(request.toString().toByteArray(Charsets.UTF_8))
                }

                val status = connection.responseCode

                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use {
                    it.readText()
                }

                if (status !in 200..299) {
                    throw Exception("Server error $status: $response")
                }

                val json = JSONObject(response)
                val reply = json.optString("reply", "")

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                handler.post {
                    removeThinking()
                    addMessage("BANTI AI: $reply")
                    speak(reply)
                }

            } catch (e: Exception) {
                handler.post {
                    removeThinking()
                    addMessage("BANTI AI: Error: ${e.message}")
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun removeThinking() {
        if (chatArea.childCount > 0) {
            val last = chatArea.getChildAt(chatArea.childCount - 1)
            if (last is TextView &&
                last.text.toString() == "BANTI AI: Thinking...") {
                chatArea.removeView(last)
            }
        }
    }

    private fun addMessage(text: String) {
        val item = TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(14, 14, 14, 14)
        }
        chatArea.addView(item)
    }

    private fun startVoiceInput() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 101
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            addMessage("BANTI AI: Speech recognition is not available.")
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

            speechRecognizer?.setRecognitionListener(
                object : android.speech.RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}

                    override fun onError(error: Int) {
                        handler.post {
                            addMessage("BANTI AI: Voice recognition error: $error")
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val words = results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        val spokenText = words?.firstOrNull()

                        if (!spokenText.isNullOrBlank()) {
                            handler.post {
                                messageInput.setText(spokenText)
                                sendMessage()
                            }
                        }
                    }

                    override fun onPartialResults(
                        partialResults: Bundle?
                    ) {}
                }
            )

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )

            speechRecognizer?.startListening(intent)

        } catch (e: Exception) {
            addMessage("BANTI AI: ${e.message}")
        }
    }

    private fun speak(text: String) {
        if (::tts.isInitialized) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "banti_reply")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        executor.shutdownNow()
        super.onDestroy()
    }
}
