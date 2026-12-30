
package com.banti.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private lateinit var theme: BantiTheme
    private lateinit var voice: BantiVoiceEngine

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var input: EditText
    private lateinit var chat: LinearLayout
    private lateinit var chatScroll: ScrollView

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private var recognizer: SpeechRecognizer? = null
    private var mode = "normal"
    private var currentScreen = "Home"

    private val workerUrl =
        "https://banti-ai-brain.bk4055304.workers.dev/"

    private val userId = "banti-android-001"

    private val themes = listOf(
        "Luxury Gold",
        "Neon Purple",
        "Pure White",
        "Dark Red",
        "Glass Cyan",
        "Love Pink"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        theme = ThemeManager.getSelectedTheme(this)
        voice = BantiVoiceEngine(this)

        showScreen("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun panel(
        color: Int = theme.surface,
        stroke: Int = theme.accent,
        radius: Int = 20
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun makeText(
        value: String,
        size: Float = 15f,
        color: Int = theme.text,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
    }

    private fun button(
        value: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 13f
            isAllCaps = false
            setTextColor(theme.text)
            background = panel(theme.surface, theme.accent, 16)

            setOnClickListener {
                action()
            }
        }
    }

    private fun addCard(
        parent: LinearLayout,
        title: String,
        subtitle: String = "",
        action: (() -> Unit)? = null
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = panel()

            if (action != null) {
                setOnClickListener {
                    action()
                }
            }
        }

        box.addView(
            makeText(title, 16f, theme.text, true)
        )

        if (subtitle.isNotBlank()) {
            box.addView(
                makeText(subtitle, 12f, theme.secondary)
            )
        }

        val params = LinearLayout.LayoutParams(
            -1,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = dp(10)
        parent.addView(box, params)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val item = button(label, action)

        val params = LinearLayout.LayoutParams(
            -1,
            dp(49)
        )

        params.bottomMargin = dp(8)
        parent.addView(item, params)
    }

    private fun heading(value: String) {
        content.addView(
            makeText(value, 20f, theme.text, true)
        )
    }

    private fun showScreen(screen: String) {
        currentScreen = screen
        theme = ThemeManager.getSelectedTheme(this)

        window.statusBarColor = theme.background
        window.navigationBarColor = theme.background

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(8))
            setBackgroundColor(theme.background)
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }

        val back = TextView(this).apply {
            text = if (screen == "Home") "👑" else "‹"
            textSize = 27f
            setTextColor(theme.accent)
            setPadding(dp(8), dp(5), dp(15), dp(5))

            setOnClickListener {
                showScreen("Home")
            }
        }

        header.addView(back)

        header.addView(
            makeText("BANTI AI", 22f, theme.text, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            makeText("● ONLINE", 10f, theme.secondary)
        )

        root.addView(header)

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(12), 0, dp(15))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(root)

        when (screen) {
            "Home" -> homeScreen()
            "Chat" -> chatScreen()
            "Settings" -> settingsScreen()
            "Appearance" -> appearanceScreen()
            "Voice" -> voiceScreen()
            "Agent" -> agentScreen()
            "Privacy" -> privacyScreen()
            "More" -> moreScreen()
        }

        bottomNavigation()
    }

    private fun avatarCard() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(16), dp(12), dp(16))
            background = panel(theme.surface, theme.accent, 25)
        }

        val avatar = TextView(this).apply {
            text = "👩🏻"
            textSize = 100f
            gravity = Gravity.CENTER
        }

        box.addView(avatar)

        box.addView(
            makeText("BANTI AI ♥", 19f, theme.accent, true)
        )

        box.addView(
            makeText(
                "Your Personal AI Companion",
                12f,
                theme.secondary
            )
        )

        content.addView(box)
    }

    private fun homeScreen() {
        heading("Hello Banti ❤️")

        content.addView(
            makeText(
                "Your personal AI companion",
                14f,
                theme.secondary
            )
        )

        avatarCard()

        addCard(
            content,
            "⚡ BANTI AI ONLINE",
            "Your AI assistant is ready"
        )

        heading("QUICK ACCESS")

        addButton(content, "🎵 Music") {
            showNotice("Music integration is not available yet")
        }

        addButton(content, "📚 Study") {
            showScreen("Chat")
            input.setText("Help me study")
        }

        addButton(content, "📝 Journal") {
            showScreen("Chat")
            input.setText("Help me write my journal")
        }

        addCard(
            content,
            "🌤 Weather",
            "Ask BANTI AI about the weather"
        )

        addCard(
            content,
            "📅 Memories",
            "Personal memory features"
        ) {
            showScreen("More")
        }

        heading("BANTI AI FEATURES")

        addButton(content, "💬 AI Chat") {
            showScreen("Chat")
        }

        addButton(content, "🎙 Voice & Emotion") {
            showScreen("Voice")
        }

        addButton(content, "🤖 AI Agent") {
            showScreen("Agent")
        }

        addButton(content, "⚙ Settings") {
            showScreen("Settings")
        }
    }

    private fun chatScreen() {
        heading("AI Chat")

        avatarCard()

        val modeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        listOf(
            "Normal",
            "Love",
            "Friendly",
            "Funny",
            "Jealous"
        ).forEach { item ->

            val modeButton = Button(this).apply {
                text = item
                textSize = 10f
                isAllCaps = false

                setOnClickListener {
                    mode = item.lowercase()
                    showNotice("$item mode selected")
                }
            }

            modeRow.addView(
                modeButton,
                LinearLayout.LayoutParams(0, dp(45), 1f)
            )
        }

        content.addView(modeRow)

        chatScroll = ScrollView(this)

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        chatScroll.addView(chat)

        content.addView(
            chatScroll,
            LinearLayout.LayoutParams(-1, dp(270))
        )

        addMessage(
            "BANTI AI",
            "Hello Boss ❤️ How can I help you?"
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        input = EditText(this).apply {
            hint = "Type a message..."
            setTextColor(theme.text)
            setHintTextColor(theme.secondary)
            background = panel(theme.surface, theme.secondary)
            maxLines = 1
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        row.addView(
            input,
            LinearLayout.LayoutParams(0, dp(52), 1f)
        )

        row.addView(
            button("🎙") {
                startVoiceInput()
            },
            LinearLayout.LayoutParams(dp(55), dp(52))
        )

        row.addView(
            button("➤") {
                sendMessage()
            },
            LinearLayout.LayoutParams(dp(60), dp(52))
        )

        content.addView(row)
    }

    private fun addMessage(
        sender: String,
        message: String
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (sender == "YOU") {
                Gravity.END
            } else {
                Gravity.START
            }

            setPadding(dp(5), dp(5), dp(5), dp(8))
        }

        box.addView(
            makeText(sender, 10f, theme.secondary, true)
        )

        val bubble = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(theme.text)
            setPadding(dp(13), dp(10), dp(13), dp(10))

            background = panel(
                theme.surface,
                if (sender == "YOU") {
                    theme.accent
                } else {
                    theme.secondary
                },
                17
            )
        }

        box.addView(bubble)
        chat.addView(box)

        chatScroll.post {
            chatScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun addMessageView(
        sender: String,
        message: String
    ): View {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        box.addView(
            makeText(sender, 10f, theme.secondary)
        )

        val bubble = makeText(
            message,
            14f,
            theme.text
        )

        bubble.background = panel()
        box.addView(bubble)
        chat.addView(box)

        return box
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()

        if (message.isBlank()) return

        addMessage("YOU", message)
        input.text.clear()

        val waiting = addMessageView(
            "BANTI AI",
            "Thinking..."
        )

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

                val body = JSONObject().apply {
                    put("userId", userId)
                    put("message", message)
                    put("mode", mode)
                }

                connection.outputStream.use {
                    it.write(body.toString().toByteArray())
                }

                val responseCode = connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val response = responseStream
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: ""

                if (responseCode !in 200..299) {
                    throw Exception("Server error: $responseCode")
                }

                val reply = JSONObject(response)
                    .optString("reply", "")

                if (reply.isBlank()) {
                    throw Exception("Empty AI response")
                }

                handler.post {

                    chat.removeView(waiting)

                    addMessage("BANTI AI", reply)

                    val prefs = getSharedPreferences(
                        "BANTI_SETTINGS",
                        MODE_PRIVATE
                    )

                    if (
                        prefs.getBoolean("voice_response", true) &&
                        prefs.getBoolean("auto_speak", true)
                    ) {
                        voice.speak(reply)
                    }
                }

            } catch (error: Exception) {

                handler.post {
                    chat.removeView(waiting)

                    addMessage(
                        "BANTI AI",
                        "Connection problem: ${error.message}"
                    )
                }

            } finally {
                connection?.disconnect()
            }
        }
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
            showNotice("Speech recognition unavailable")
            return
        }

        recognizer?.destroy()

        recognizer = SpeechRecognizer
            .createSpeechRecognizer(this)

        recognizer?.setRecognitionListener(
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
                        showNotice("Voice error: $error")
                    }
                }

                override fun onResults(results: Bundle?) {

                    val words = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    val spoken = words?.firstOrNull()

                    handler.post {
                        if (!spoken.isNullOrBlank()) {
                            input.setText(spoken)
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

        recognizer?.startListening(intent)
    }

    private fun settingsScreen() {
        heading("Settings")

        avatarCard()

        addButton(content, "👑 Appearance & Theme") {
            showScreen("Appearance")
        }

        addButton(content, "🎙 Voice & Emotion") {
            showScreen("Voice")
        }

        addButton(content, "🤖 AI Agent") {
            showScreen("Agent")
        }

        addButton(content, "🔐 Privacy & Security") {
            showScreen("Privacy")
        }

        addButton(content, "✨ More Features") {
            showScreen("More")
        }

        addButton(content, "Reset Settings") {

            getSharedPreferences(
                "BANTI_SETTINGS",
                MODE_PRIVATE
            ).edit().clear().apply()

            theme = ThemeManager.getSelectedTheme(this)
            showScreen("Settings")
        }
    }

    private fun appearanceScreen() {
        heading("Appearance & Theme")

        addCard(
            content,
            "Personalize BANTI AI",
            "Choose your favorite theme"
        )

        themes.forEach { name ->

            val selected = theme.name == name

            addButton(
                content,
                (if (selected) "✓ " else "") + name
            ) {

                getSharedPreferences(
                    "BANTI_SETTINGS",
                    MODE_PRIVATE
                ).edit()
                    .putString("theme", name)
                    .apply()

                theme = ThemeManager.getSelectedTheme(this)
                showScreen("Appearance")
            }
        }

        heading("Avatar Preview")

        avatarCard()

        addCard(
            content,
            "Avatar Outfit",
            "Theme outfit: ${theme.avatarOutfit}"
        )

        addButton(content, "Apply Theme") {
            showScreen("Home")
        }
    }

    private fun voiceScreen() {
        heading("Voice & Emotion")

        avatarCard()

        heading("VOICE TYPE")

        listOf("Female", "Male").forEach { name ->

            addButton(content, name) {

                getSharedPreferences(
                    "BANTI_SETTINGS",
                    MODE_PRIVATE
                ).edit()
                    .putString("voice", name)
                    .apply()

                showNotice("$name voice preference saved")
            }
        }

        heading("EMOTION MODE")

        val modes = listOf(
            "Love Mode ❤️",
            "Jealous Mode 😏",
            "Funny Mode 😂",
            "Friendly Mode 😊",
            "Normal Mode 🙂"
        )

        modes.forEach { name ->

            addButton(content, name) {

                mode = when {
                    name.startsWith("Love") -> "love"
                    name.startsWith("Jealous") -> "jealous"
                    name.startsWith("Funny") -> "funny"
                    name.startsWith("Friendly") -> "friendly"
                    else -> "normal"
                }

                showNotice("$name selected")
            }
        }

        addButton(content, "▶ Test Voice") {
            voice.speak(
                "Hello Banti. I am ready to help you."
            )
        }
    }

    private fun agentScreen() {
        heading("AI Agent")

        avatarCard()

        addCard(
            content,
            "Agent Mode",
            "Phone actions need Android permissions"
        )

        addButton(content, "▶ Open YouTube") {
            openApp("com.google.android.youtube")
        }

        addButton(content, "● Open WhatsApp") {
            openApp("com.whatsapp")
        }

        addButton(content, "🌐 Open Chrome") {
            openApp("com.android.chrome")
        }

        addButton(content, "◎ Open Instagram") {
            openApp("com.instagram.android")
        }

        addButton(content, "⌂ Go Home") {

            val service = BantiAccessibilityService.instance

            if (service?.goHome() != true) {
                showNotice(
                    "Enable BANTI AI Accessibility Service first"
                )
            }
        }

        addButton(content, "← Go Back") {

            val service = BantiAccessibilityService.instance

            if (service?.goBack() != true) {
                showNotice(
                    "Enable Accessibility Service first"
                )
            }
        }

        addButton(content, "↕ Scroll Down") {

            val service = BantiAccessibilityService.instance

            if (service?.scrollDown() != true) {
                showNotice(
                    "Enable Accessibility Service first"
                )
            }
        }

        addButton(content, "⚙ Accessibility Settings") {

            startActivity(
                Intent(
                    android.provider.Settings
                        .ACTION_ACCESSIBILITY_SETTINGS
                )
            )
        }
    }

    private fun privacyScreen() {
        heading("Privacy & Security")

        addCard(
            content,
            "🛡 Data Privacy",
            "Your app settings are stored locally."
        )

        addCard(
            content,
            "🎙 Microphone Permission",
            "Microphone is requested when voice input is activated."
        )

        addSwitch("Chat History", "chat_history", true)
        addSwitch("AI Memory", "ai_memory", true)
        addSwitch("Voice Response", "voice_response", true)
        addSwitch("Auto Speak", "auto_speak", true)

        addCard(
            content,
            "🔒 App Lock",
            "App lock is not implemented yet."
        )
    }

    private fun addSwitch(
        label: String,
        key: String,
        defaultValue: Boolean
    ) {

        val prefs = getSharedPreferences(
            "BANTI_SETTINGS",
            MODE_PRIVATE
        )

        val toggle = Switch(this).apply {

            text = label
            setTextColor(theme.text)

            isChecked = prefs.getBoolean(
                key,
                defaultValue
            )

            setOnCheckedChangeListener { _, checked ->

                prefs.edit()
                    .putBoolean(key, checked)
                    .apply()
            }
        }

        val box = LinearLayout(this).apply {

            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = panel()

            addView(toggle)
        }

        val params = LinearLayout.LayoutParams(
            -1,
            -2
        )

        params.bottomMargin = dp(8)

        content.addView(box, params)
    }

    private fun moreScreen() {
        heading("More Features")

        addCard(
            content,
            "🧠 Memories",
            "Memory settings and chat history"
        )

        addCard(
            content,
            "🖼 Gallery",
            "Media access needs implementation"
        )

        addCard(
            content,
            "🧰 Tools",
            "Calculator, translator and utilities"
        )

        addCard(
            content,
            "📞 Quick Actions",
            "Calls and messages require confirmation"
        )

        addCard(
            content,
            "💬 Feedback",
            "Share your feedback"
        )

        addCard(
            content,
            "⭐ Rate Us",
            "Thank you for using BANTI AI ❤️"
        )

        addButton(content, "Open AI Chat") {
            showScreen("Chat")
        }
    }

    private fun bottomNavigation() {

        val nav = LinearLayout(this).apply {

            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER

            setPadding(0, dp(5), 0, dp(5))
            background = panel(
                theme.surface,
                theme.accent,
                18
            )
        }

        val destinations = listOf(
            "⌂\nHome",
            "✦\nChat",
            "◈\nAgent",
            "⚙\nSettings"
        )

        destinations.forEach { label ->

            val target = label.substringAfter("\n")

            val item = TextView(this).apply {

                text = label
                gravity = Gravity.CENTER
                textSize = 12f

                setTextColor(
                    if (currentScreen == target) {
                        theme.accent
                    } else {
                        theme.text
                    }
                )

                setPadding(
                    dp(5),
                    dp(5),
                    dp(5),
                    dp(5)
                )

                setOnClickListener {
                    showScreen(target)
                }
            }

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, dp(52), 1f)
            )
        }

        root.addView(nav)
    }

    private fun openApp(packageName: String) {

        try {

            val launchIntent =
                packageManager.getLaunchIntentForPackage(
                    packageName
                )

            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                showNotice("App is not installed")
            }

        } catch (error: Exception) {
            showNotice("Unable to open app")
        }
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

        recognizer?.destroy()
        recognizer = null

        voice.shutdown()
        executor.shutdownNow()

        super.onDestroy()
    }
}
