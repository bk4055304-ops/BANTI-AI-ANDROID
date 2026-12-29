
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
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var chatArea: LinearLayout
    private lateinit var messageInput: EditText
    private lateinit var scrollView: ScrollView
    private lateinit var tts: TextToSpeech
    private lateinit var appTheme: BantiTheme

    private var appliedThemeName = ""

    private var speechRecognizer: SpeechRecognizer? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private var mode = "normal"
    private var modeIndex = 0

    private val modes = listOf("normal", "love", "funny", "jealous")

    private val modeNames = listOf(
        "NORMAL",
        "LOVE",
        "FUNNY",
        "JEALOUS"
    )

    private val userId = "banti-android-001"

    private val workerUrl =
        "https://banti-ai-brain.bk4055304.workers.dev/"

    private val backgroundColor: Int
        get() = appTheme.background

    private val cardColor: Int
        get() = appTheme.surface

    private val accentColor: Int
        get() = appTheme.accent

    private val secondaryColor: Int
        get() = appTheme.secondary

    private val textColor: Int
        get() = appTheme.text

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appTheme = ThemeManager.getSelectedTheme(this)
        tts = TextToSpeech(this, this)

        buildInterface()
    }

    override fun onResume() {
        super.onResume()

        val selectedTheme = ThemeManager.getSelectedTheme(this)

        if (appliedThemeName != selectedTheme.name) {
            appTheme = selectedTheme
            buildInterface()
        }
    }

    private fun buildInterface() {

        appliedThemeName = appTheme.name

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            setBackgroundColor(backgroundColor)
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(17), dp(12), dp(17))
            background = panel(cardColor, accentColor, 22)
        }

        val title = TextView(this).apply {
            text = "✦ BANTI AI"
            textSize = 28f
            setTextColor(textColor)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "YOUR PERSONAL AI ASSISTANT"
            textSize = 10f
            setTextColor(secondaryColor)
            gravity = Gravity.CENTER
        }

        header.addView(title)
        header.addView(subtitle)

        // MODE BUTTON
        val modeButton = makeButton(
            "MODE  •  ${modeNames[modeIndex]}",
            accentColor
        )

        modeButton.setOnClickListener {
            modeIndex = (modeIndex + 1) % modes.size
            mode = modes[modeIndex]
            modeButton.text = "MODE  •  ${modeNames[modeIndex]}"
        }

        // CHAT CARD
        val chatCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = panel(cardColor, secondaryColor, 22)
        }

        val chatHeading = TextView(this).apply {
            text = "✦  CHAT WITH BANTI"
            textSize = 14f
            setTextColor(secondaryColor)
            setPadding(dp(10), dp(10), dp(10), dp(12))
            setTypeface(null, Typeface.BOLD)
        }

        chatArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        scrollView = ScrollView(this).apply {
            isFillViewport = true
            addView(chatArea)
        }

        chatCard.addView(chatHeading)

        chatCard.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        // MESSAGE BAR
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = panel(cardColor, accentColor, 20)
        }

        messageInput = EditText(this).apply {
            hint = "Message BANTI AI..."
            setHintTextColor(Color.GRAY)
            setTextColor(textColor)
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = panel(
                backgroundColor,
                secondaryColor,
                15
            )
        }

        val micButton = makeButton("🎙", accentColor)

        micButton.setOnClickListener {
            startVoiceInput()
        }

        val sendButton = makeButton("➤", secondaryColor)

        sendButton.setOnClickListener {
            sendMessage()
        }

        bottom.addView(
            messageInput,
            LinearLayout.LayoutParams(0, dp(52), 1f)
        )

        bottom.addView(
            micButton,
            LinearLayout.LayoutParams(dp(55), dp(52))
        )

        bottom.addView(
            sendButton,
            LinearLayout.LayoutParams(dp(60), dp(52))
        )

        // BOTTOM NAVIGATION
        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }

        val home = makeNavButton("⌂\nHome")
        val chat = makeNavButton("✦\nChat")
        val agent = makeNavButton("◈\nAgent")
        val settings = makeNavButton("⚙\nSettings")

        home.setOnClickListener {
            showNotice("BANTI AI Home")
        }

        chat.setOnClickListener {
            showNotice("You are in Chat")
        }

        agent.setOnClickListener {
            startActivity(
                Intent(this, AgentActivity::class.java)
            )
        }

        settings.setOnClickListener {
            startActivity(
                Intent(this, SettingsActivity::class.java)
            )
        }

        navigation.addView(home, navParams())
        navigation.addView(chat, navParams())
        navigation.addView(agent, navParams())
        navigation.addView(settings, navParams())

        // MAIN LAYOUT
        main.addView(header)

        main.addView(
            modeButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        )

        main.addView(
            chatCard,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        main.addView(
            bottom,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(66)
            ).apply {
                topMargin = dp(12)
            }
        )

        main.addView(navigation)

        setContentView(main)

        addMessage(
            "BANTI AI",
            "Hello! I'm BANTI AI. How can I help you?"
        )
    }

    // SEND MESSAGE TO CLOUDFLARE WORKER
    private fun sendMessage() {

        val message = messageInput.text.toString().trim()

        if (message.isEmpty()) return

        addMessage("YOU", message)
        messageInput.text.clear()

        val thinking = addMessage(
            "BANTI AI",
            "Thinking..."
        )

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
                    "Content-Type",
                    "application/json"
                )

                val request = JSONObject().apply {
                    put("userId", userId)
                    put("message", message)
                    put("mode", mode)
                }

                connection.outputStream.use {
                    it.write(
                        request.toString()
                            .toByteArray(Charsets.UTF_8)
                    )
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
                    throw Exception(
                        "Server error $status: $response"
                    )
                }

                val json = JSONObject(response)
                val reply = json.optString("reply", "")

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                handler.post {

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
                        speak(reply)
                    }
                }

            } catch (e: Exception) {

                handler.post {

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

    // CHAT MESSAGE DESIGN
    private fun addMessage(
        sender: String,
        message: String
    ): View {

        val isUser = sender == "YOU"

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isUser) Gravity.END else Gravity.START
            setPadding(0, dp(4), 0, dp(9))
        }

        val name = TextView(this).apply {
            text = sender
            textSize = 10f
            setTextColor(
                if (isUser) accentColor else secondaryColor
            )
            setPadding(dp(5), dp(2), dp(5), dp(4))
        }

        val bubble = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(textColor)
            setPadding(dp(14), dp(12), dp(14), dp(12))

            background = panel(
                if (isUser) cardColor else backgroundColor,
                if (isUser) accentColor else secondaryColor,
                17
            )
        }

        container.addView(name)
        container.addView(bubble)

        chatArea.addView(container)

        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }

        return container
    }

    // VOICE INPUT
    private fun startVoiceInput() {

        if (checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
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
                    override fun onEvent(
                        eventType: Int,
                        params: Bundle?
                    ) {}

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

                    override fun onPartialResults(
                        partialResults: Bundle?
                    ) {}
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

    // TEXT TO SPEECH
    private fun speak(text: String) {
        if (::tts.isInitialized) {
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "banti_reply"
            )
        }
    }

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {

            val prefs = getSharedPreferences(
                "BANTI_SETTINGS",
                MODE_PRIVATE
            )

            val language = prefs.getString(
                "language",
                "Hindi"
            )

            tts.language = when (language) {
                "English" -> Locale.US
                else -> Locale("hi", "IN")
            }
        }
    }

    // DESIGN HELPERS
    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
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

    private fun makeButton(
        label: String,
        color: Int
    ): Button {

        return Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(textColor)
            isAllCaps = false
            minWidth = dp(45)

            background = panel(
                color,
                secondaryColor,
                15
            )
        }
    }

    private fun makeNavButton(label: String): Button {

        return Button(this).apply {
            text = label
            textSize = 11f
            setTextColor(textColor)
            isAllCaps = false

            background = panel(
                cardColor,
                secondaryColor,
                13
            )
        }
    }

    private fun navParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            0,
            dp(55),
            1f
        ).apply {
            setMargins(dp(3), 0, dp(3), 0)
        }
    }

    private fun showNotice(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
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
