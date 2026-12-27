
package com.banti.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var chatArea: LinearLayout
    private lateinit var messageInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(12, 14, 25)
        window.navigationBarColor = Color.rgb(12, 14, 25)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 16)
            setBackgroundColor(Color.rgb(12, 14, 25))
        }

        val header = TextView(this).apply {
            text = "✦  BANTI AI"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 20, 8, 25)
        }

        chatArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 20, 10, 20)
        }

        val scroll = ScrollView(this).apply {
            addView(chatArea)
            isFillViewport = true
        }

        val welcome = TextView(this).apply {
            text = "Hello! I'm BANTI AI\n\nYour personal AI assistant.\n\nHow can I help you today?"
            textSize = 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(15, 60, 15, 60)
        }

        chatArea.addView(welcome)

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
            setPadding(15, 12, 15, 12)
            setBackgroundColor(Color.rgb(35, 39, 56))
        }

        val send = Button(this).apply {
            text = "Send"
            setOnClickListener {
                sendMessage()
            }
        }

        val mic = Button(this).apply {
            text = "🎙"
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Voice feature coming soon",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        bottom.addView(
            messageInput,
            LinearLayout.LayoutParams(0, 58, 1f)
        )
        bottom.addView(mic)
        bottom.addView(send)

        main.addView(header)
        main.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )
        main.addView(bottom)

        setContentView(main)
    }

    private fun sendMessage() {
        val message = messageInput.text.toString().trim()

        if (message.isEmpty()) return

        addMessage("You: $message")
        messageInput.text.clear()

        addMessage("BANTI AI: AI connection will be added next.")
    }

    private fun addMessage(text: String) {
        val item = TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
        }

        chatArea.addView(item)
    }
}
