
package com.banti.ai

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class AgentActivity : Activity() {

    private lateinit var appTheme: BantiTheme

    private val bg: Int
        get() = appTheme.background

    private val surface: Int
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
        buildAgentScreen()
    }

    private fun buildAgentScreen() {

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(22))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "◈ BANTI AI AGENT"
            textSize = 25f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }

        val subtitle = TextView(this).apply {
            text = "YOUR PERSONAL PHONE ASSISTANT"
            textSize = 12f
            setTextColor(secondary)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(25))
        }

        content.addView(title)
        content.addView(subtitle)

        addSection(content, "APP CONTROL")

        addAgentButton(content, "▶  Open YouTube") {
            openApp("com.google.android.youtube")
        }

        addAgentButton(content, "●  Open WhatsApp") {
            openApp("com.whatsapp")
        }

        addAgentButton(content, "🌐  Open Chrome") {
            openApp("com.android.chrome")
        }

        addAgentButton(content, "◎  Open Instagram") {
            openApp("com.instagram.android")
        }

        addSection(content, "PHONE CONTROL")

        addAgentButton(content, "⚙  Accessibility Settings") {
            startActivity(
                Intent(
                    android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
                )
            )
        }

        addAgentButton(content, "←  Go Back") {
            finish()
        }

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
            setPadding(dp(5), dp(18), dp(5), dp(10))
        }

        parent.addView(label)
    }

    private fun addAgentButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = label
            textSize = 15f
            isAllCaps = false
            setTextColor(textColor)

            background = panel(
                surface,
                accent,
                18
            )

            setOnClickListener {
                action()
            }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(58)
        ).apply {
            bottomMargin = dp(12)
        }

        parent.addView(button, params)
    }

    private fun openApp(packageName: String) {

        try {

            val launchIntent =
                packageManager.getLaunchIntentForPackage(packageName)

            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                Toast.makeText(
                    this,
                    "This app is not installed",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Unable to open app",
                Toast.LENGTH_SHORT
            ).show()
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
}
