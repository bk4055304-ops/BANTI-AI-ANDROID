
package com.banti.ai

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var chatArea: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var chatScrollView: ScrollView
    private lateinit var voiceEngine: BantiVoiceEngine
    private lateinit var appTheme: BantiTheme

    private var speechRecognizer: SpeechRecognizer? = null
    private var selectedMode = "normal"

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private val userId = "banti-android-001"
    private val workerUrl =
        "https://banti-ai-brain.bk4055304.workers.dev/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appTheme = ThemeManager.getSelectedTheme(this)
        voiceEngine = BantiVoiceEngine(this)

        buildInterface()
    }

    override fun onResume() {
        super.onResume()

        if (::appTheme.isInitialized) {
            val selected = ThemeManager.getSelectedTheme(this)

            if (selected.name != appTheme.name) {
                appTheme = selected
                buildInterface()
            }
        }
    }

    private fun buildInterface() {
        setContentView(R.layout.activity_main)

        applyThemeToScreen()

        chatArea = findViewById(R.id.chatArea)
        messageInput = findViewById(R.id.messageInput)
        chatScrollView = findViewById(R.id.chatScrollView)

        findViewById<View>(R.id.settingsButton).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<View>(R.id.micButton).setOnClickListener {
            startVoiceInput()
        }

        findViewById<View>(R.id.sendButton).setOnClickListener {
            sendMessage()
        }

        findViewById<View>(R.id.navHome).setOnClickListener {
            showNotice("You are on BANTI AI Home")
        }

        findViewById<View>(R.id.navChat).setOnClickListener {
            messageInput.requestFocus()
        }

        findViewById<View>(R.id.navAgent).setOnClickListener {
            startActivity(Intent(this, AgentActivity::class.java))
        }

        findViewById<View>(R.id.navSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        setupModes()

        addMessage(
            "BANTI AI",
            "Hello Banti! I'm ready. How can I help you?"
        )
    }

    private fun applyThemeToScreen() {
        window.statusBarColor = appTheme.background
        window.navigationBarColor = appTheme.background

        val root = findViewById<View>(R.id.mainRoot)
        root.setBackgroundColor(appTheme.background)

        styleViewTree(root)

        findViewById<View>(R.id.avatarStatus)
            .setBackgroundColor(android.graphics.Color.TRANSPARENT)

        (findViewById<View>(R.id.avatarStatus) as? TextView)
            ?.setTextColor(appTheme.accent)

        (findViewById<View>(R.id.settingsButton) as? TextView)
            ?.setTextColor(appTheme.text)

        val message = findViewById<EditText>(R.id.messageInput)
        message.setTextColor(appTheme.text)
        message.setHintTextColor(appTheme.secondary)

        val accentTextIds = listOf(
            R.id.avatarStatus
        )

        accentTextIds.forEach { id ->
            findViewById<View>(id).let { view ->
                (view as? TextView)?.setTextColor(appTheme.accent)
            }
        }
    }

    private fun styleViewTree(view: View) {
        when (view) {
            is LinearLayout -> {
                if (view.id != R.id.mainRoot) {
                    view.background = panel(
                        appTheme.surface,
                        appTheme.secondary,
                        18
                    )
                }
            }

            is Button -> {
                view.backgroundTintList =
                    ColorStateList.valueOf(appTheme.accent)
                view.setTextColor(
                    if (appTheme.name == "Pure White") {
                        android.graphics.Color.WHITE
                    } else {
                        appTheme.text
                    }
                )
            }

            is EditText -> {
                view.setTextColor(appTheme.text)
                view.setHintTextColor(appTheme.secondary)
            }

            is TextView -> {
                view.setTextColor(appTheme.text)
            }
        }

        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                styleViewTree(view.getChildAt(index))
            }
        }
    }

    private fun setupModes() {
        val modeButtons = mapOf(
            "normal" to R.id.modeNormal,
            "love" to R.id.modeLove,
            "friendly" to R.id.modeFriendly,
            "funny" to R.id.modeFunny,
            "jealous" to R.id.modeJealous
        )

        modeButtons.forEach { (modeName, buttonId) ->
            findViewById<Button>(buttonId).setOnClickListener {
                selectedMode = modeName

                val displayName =
                    modeName.replaceFirstChar { it.uppercase() }

                showNotice("$displayName Mode Selected")
            }
        }
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()

        if (message.isEmpty()) return

        val modeAtSend = selectedMode

        addMessage("YOU", message)
        messageInput.text.clear()

        val thinking = addMessage("BANTI AI", "Thinking...")

        executor.execute {
            var connection: HttpURLConnection? = null

            try {
                connection = URL(workerUrl)
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                val request = JSONObject().apply {
                    put("userId", userId)
                    put("message", message)
                    put("mode", modeAtSend)
                }

                connection.outputStream.use {
                    it.write(
                        request.toString().toByteArray(Charsets.UTF_8)
                    )
                }

                val status = connection.responseCode

                val stream = if (status in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream?.bufferedReader()?.use {
                    it.readText()
                } ?: ""

                if (status !in 200..299) {
                    throw Exception("Server error $status: $response")
                }

                val json = JSONObject(response)
                val reply = json.optString("reply", "")

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                handler.post {
                    if (isFinishing || isDestroyed) return@post

                    chatArea.removeView(thinking)
                    addMessage("BANTI AI", reply)

                    val prefs = getSharedPreferences(
                        "BANTI_SETTINGS",
                        MODE_PRIVATE
                    )

                    val voiceResponse = prefs.getBoolean(
                        "voice_response",
                        true
                    )

                    val autoSpeak = prefs.getBoolean(
                        "auto_speak",
                        true
                    )

                    if (voiceResponse && autoSpeak) {
                        voiceEngine.speak(reply)
                    }
                }

            } catch (e: Exception) {
                handler.post {
                    if (isFinishing || isDestroyed) return@post

                    chatArea.removeView(thinking)

                    addMessage(
                        "BANTI AI",
                        "Connection error: ${e.message}"
                    )
                }

            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun addMessage(
        sender: String,
        message: String
    ): View {
        val isUser = sender == "YOU"

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            gravity = if (isUser) {
                Gravity.END
            } else {
                Gravity.START
            }

            setPadding(0, dp(5), 0, dp(8))
        }

        val name = TextView(this).apply {
            text = sender
            textSize = 10f

            setTextColor(
                if (isUser) appTheme.accent
                else appTheme.secondary
            )

            setPadding(dp(5), dp(2), dp(5), dp(4))
        }

        val bubble = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(appTheme.text)

            setPadding(
                dp(14),
                dp(12),
                dp(14),
                dp(12)
            )

            background = panel(
                if (isUser) appTheme.surface
                else appTheme.background,
                if (isUser) appTheme.accent
                else appTheme.secondary,
                17
            )

            maxWidth = dp(290)
        }

        container.addView(name)
        container.addView(bubble)
        chatArea.addView(container)

        chatScrollView.post {
            chatScrollView.fullScroll(View.FOCUS_DOWN)
        }

        return container
    }

    private fun startVoiceInput() {
        if (
            checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                101
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            addMessage(
                "BANTI AI",
                "Speech recognition is not available."
            )
            return
        }

        try {
            speechRecognizer?.destroy()

            speechRecognizer =
                SpeechRecognizer.createSpeechRecognizer(this)

            speechRecognizer?.setRecognitionListener(
                object : android.speech.RecognitionListener {

                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                    override fun onPartialResults(partialResults: Bundle?) {}

                    override fun onError(error: Int) {
                        handler.post {
                            addMessage(
                                "BANTI AI",
                                "Voice recognition error: $error"
                            )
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
                }
            )

            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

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
            addMessage(
                "BANTI AI",
                "Voice error: ${e.message}"
            )
        }
    }

    private fun panel(
        color: Int,
        stroke: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }

    private fun showNotice(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode == 101 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startVoiceInput()
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()

        if (::voiceEngine.isInitialized) {
            voiceEngine.shutdown()
        }

        executor.shutdownNow()
        super.onDestroy()
    }
}
