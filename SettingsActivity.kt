package com.banti.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import android.content.SharedPreferences

class SettingsActivity : Activity() {

    private lateinit var prefs: SharedPreferences

    private val themes = arrayOf(
        "Luxury Gold",
        "Neon Purple",
        "Pure White",
        "Dark Red",
        "Glass Cyan",
        "Love Pink"
    )

    private val languages = arrayOf(
        "Hindi",
        "English",
        "Hinglish"
    )

    private val voices = arrayOf(
        "Female Voice",
        "Male Voice"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(
            "BANTI_SETTINGS",
            MODE_PRIVATE
        )

        buildSettings()
    }

    private fun buildSettings() {

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            setBackgroundColor(Color.rgb(12, 10, 25))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "⚙ BANTI AI SETTINGS"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(15), 0, dp(25))
        }

        content.addView(heading)

        // APPEARANCE
        addSection(content, "APPEARANCE & THEME")

        addSelector(
            content,
            "Choose App Theme",
            themes,
            "theme"
        )

        // VOICE
        addSection(content, "VOICE & LANGUAGE")

        addSelector(
            content,
            "AI Voice",
            voices,
            "voice"
        )

        addSelector(
            content,
            "App Language",
            languages,
            "language"
        )

        // PERSONALIZATION
        addSection(content, "PERSONALIZATION")

        addSwitch(
            content,
            "Voice Response",
            "voice_response",
            true
        )

        addSwitch(
            content,
            "Auto Speak Replies",
            "auto_speak",
            true
        )

        addSwitch(
            content,
            "Save Chat History",
            "save_history",
            true
        )

        addSwitch(
            content,
            "AI Memory",
            "ai_memory",
            true
        )

        // PRIVACY
        addSection(content, "PRIVACY & SECURITY")

        val privacy = makeButton("Privacy Information")
        privacy.setOnClickListener {
            Toast.makeText(
                this,
                "Your settings are stored on this device.",
                Toast.LENGTH_LONG
            ).show()
        }

        content.addView(
            privacy,
            layoutParams()
        )

        val back = makeButton("← BACK TO BANTI AI")

        back.setOnClickListener {
            finish()
        }

        content.addView(back, layoutParams())

        scroll.addView(content)

        main.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1,
                -1
            )
        )

        setContentView(main)
    }

    private fun addSection(
        parent: LinearLayout,
        title: String
    ) {

        val section = TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(Color.rgb(0, 225, 255))
            typeface = Typeface.DEFAULT_BOLD
            setPadding(
                dp(5),
                dp(22),
                dp(5),
                dp(10)
            )
        }

        parent.addView(section)
    }

    private fun addSelector(
        parent: LinearLayout,
        label: String,
        options: Array<String>,
        key: String
    ) {

        val card = makeCard()

        val title = TextView(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
        }

        val spinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            options
        )

        spinner.adapter = adapter

        val saved = prefs.getString(
            key,
            options[0]
        )

        val selected = options.indexOf(saved)

        if (selected >= 0) {
            spinner.setSelection(selected)
        }

        spinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parentView: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    prefs.edit()
                        .putString(key, options[position])
                        .apply()
                }

                override fun onNothingSelected(
                    parentView: android.widget.AdapterView<*>?
                ) {}
            }

        card.addView(title)
        card.addView(spinner)

        parent.addView(card, layoutParams())
    }

    private fun addSwitch(
        parent: LinearLayout,
        label: String,
        key: String,
        defaultValue: Boolean
    ) {

        val card = makeCard()

        val toggle = Switch(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)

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

        card.addView(toggle)

        parent.addView(card, layoutParams())
    }

    private fun makeCard(): LinearLayout {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                dp(15),
                dp(12),
                dp(15),
                dp(12)
            )

            background = GradientDrawable().apply {
                setColor(Color.rgb(32, 24, 49))
                cornerRadius = dp(17).toFloat()
                setStroke(
                    dp(1),
                    Color.rgb(120, 65, 175)
                )
            }
        }
    }

    private fun makeButton(label: String): Button {

        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(Color.WHITE)

            background = GradientDrawable().apply {
                setColor(Color.rgb(105, 43, 160))
                cornerRadius = dp(15).toFloat()
                setStroke(
                    dp(1),
                    Color.rgb(0, 220, 255)
                )
            }
        }
    }

    private fun layoutParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            -1,
            -2
        ).apply {
            bottomMargin = dp(12)
        }
    }

    private fun dp(value: Int): Int {
        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
