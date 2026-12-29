
package com.banti.ai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class AgentActivity : Activity() {

    private val backgroundColor = Color.rgb(13, 10, 28)
    private val accentColor = Color.rgb(0, 220, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 22)
            setBackgroundColor(backgroundColor)
        }

        val title = TextView(this).apply {
            text = "BANTI AI AGENT"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Your personal phone assistant"
            textSize = 14f
            setTextColor(accentColor)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 28)
        }

        root.addView(title)
        root.addView(subtitle)

        addAgentButton(root, "Open YouTube") {
            openApp("com.google.android.youtube")
        }

        addAgentButton(root, "Open WhatsApp") {
            openApp("com.whatsapp")
        }

        addAgentButton(root, "Open Chrome") {
            openApp("com.android.chrome")
        }

        addAgentButton(root, "Open Instagram") {
            openApp("com.instagram.android")
        }

        addAgentButton(root, "Phone Control Settings") {
            startActivity(
                Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
            )
        }

        addAgentButton(root, "Go Back") {
            finish()
        }

        setContentView(root)
    }

    private fun addAgentButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.rgb(35, 25, 65))
                setStroke(2, accentColor)
                cornerRadius = 24f
            }
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            58
        ).apply {
            bottomMargin = 12
        }

        parent.addView(button, params)
    }

    private fun openApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)

        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(
                this,
                "This app is not installed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
