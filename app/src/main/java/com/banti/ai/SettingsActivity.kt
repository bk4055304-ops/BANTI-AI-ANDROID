
package com.banti.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class SettingsActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("BANTI_SETTINGS", MODE_PRIVATE)
    }

    private lateinit var appTheme: BantiTheme

    private val themes = arrayOf(
        "Luxury Gold",
        "Neon Purple",
        "Pure White",
        "Dark Red",
        "Glass Cyan",
        "Love Pink"
    )

    private val voices = arrayOf("Female", "Male")

    private val languages = arrayOf(
        "Hindi",
        "English",
        "Multilingual"
    )

    private val bg: Int
        get() = appTheme.background

    private val card: Int
        get() = appTheme.surface

    private val accent: Int
        get() = appTheme.accent

    private val secondary: Int
        get() = appTheme.secondary

    private val textColor: Int
        get() = appTheme.text

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appTheme = ThemeManager.getSelectedTheme(this)
        buildSettings()
    }

    private fun buildSettings() {

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "⚙ BANTI AI SETTINGS"
            textSize = 24f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(22))
        }

        content.addView(title)

        addSection(content, "APPEARANCE & THEME")

        addSelector(
            content,
            "App Theme",
            themes,
            "theme",
            "Neon Purple"
        )

        addSection(content, "VOICE & LANGUAGE")

        addSelector(
            content,
            "AI Voice",
            voices,
            "voice",
            "Female"
        )

        addSelector(
            content,
            "Language",
            languages,
            "language",
            "Hindi"
        )

        addSection(content, "PERSONALIZATION")

        addSwitch(
            content,
            "Voice Response",
            "voice_response",
            true
        )

        addSwitch(
            content,
            "Auto Speak AI Replies",
            "auto_speak",
            true
        )

        addSwitch(
            content,
            "Save Chat History",
            "chat_history",
            true
        )

        addSwitch(
            content,
            "AI Memory",
            "ai_memory",
            true
        )

        addSection(content, "PRIVACY & SECURITY")

        val privacyText = TextView(this).apply {
            text = "Your settings and preferences are stored locally on this device. Microphone access is used for voice input when you activate it."
            textSize = 13f
            setTextColor(textColor)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = panel(card, secondary, 16)
        }

        content.addView(privacyText, marginParams())

        val backButton = makeButton("← BACK TO BANTI AI")

        backButton.setOnClickListener {
            finish()
        }

        content.addView(backButton, marginParams())

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private fun addSection(
        parent: LinearLayout,
        heading: String
    ) {

        val label = TextView(this).apply {
            text = heading
            textSize = 14f
            setTextColor(secondary)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(5), dp(20), dp(5), dp(10))
        }

        parent.addView(label)
    }

    private fun addSelector(
        parent: LinearLayout,
        heading: String,
        options: Array<String>,
        key: String,
        defaultValue: String
    ) {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = panel(card, secondary, 17)
        }

        val label = TextView(this).apply {
            text = heading
            textSize = 15f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
        }

        val spinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            options
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter

        val savedValue = prefs.getString(key, defaultValue)
        val selectedIndex = options.indexOf(savedValue)

        spinner.setSelection(
            if (selectedIndex >= 0) selectedIndex else 0
        )

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parentView: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    val newValue = options[position]
                    val oldValue = prefs.getString(key, defaultValue)

                    if (oldValue != newValue) {

                        prefs.edit()
                            .putString(key, newValue)
                            .apply()

                        if (key == "theme") {
                            appTheme = ThemeManager.getSelectedTheme(
                                this@SettingsActivity
                            )
                            buildSettings()
                        }
                    }
                }

                override fun onNothingSelected(
                    parentView: AdapterView<*>?
                ) {}
            }

        box.addView(label)

        box.addView(
            spinner,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )
        )

        parent.addView(box, marginParams())
    }

    private fun addSwitch(
        parent: LinearLayout,
        heading: String,
        key: String,
        defaultValue: Boolean
    ) {

        val toggle = Switch(this).apply {
            text = heading
            textSize = 14f
            setTextColor(textColor)
            isChecked = prefs.getBoolean(key, defaultValue)

            setOnCheckedChangeListener { _, checked ->
                prefs.edit()
                    .putBoolean(key, checked)
                    .apply()
            }
        }

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = panel(card, secondary, 15)
            addView(toggle)
        }

        parent.addView(box, marginParams())
    }

    private fun makeButton(textValue: String): Button {

        return Button(this).apply {
            text = textValue
            textSize = 14f
            isAllCaps = false
            setTextColor(textColor)
            background = panel(accent, secondary, 17)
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

    private fun marginParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(10)
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
