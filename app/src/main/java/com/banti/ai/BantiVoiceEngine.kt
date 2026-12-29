package com.banti.ai

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import java.util.Locale

/**
 * Central voice layer for BANTI AI.
 * Android installed TTS voices are the initial fallback.
 * A neural/cloud TTS provider can be connected later.
 */
class BantiVoiceEngine(
    context: Context,
    private val onReady: (Boolean) -> Unit = {}
) {

    enum class Style {
        SWEET,
        NATURAL,
        PROFESSIONAL,
        EMOTIONAL
    }

    private val appContext = context.applicationContext

    private val prefs = appContext.getSharedPreferences(
        "BANTI_SETTINGS",
        Context.MODE_PRIVATE
    )

    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var pendingText: String? = null

    init {
        textToSpeech = TextToSpeech(
            appContext,
            TextToSpeech.OnInitListener { status ->

                isReady = status == TextToSpeech.SUCCESS

                if (isReady) {
                    applyCurrentSettings()

                    val waitingText = pendingText
                    pendingText = null

                    if (!waitingText.isNullOrBlank()) {
                        speak(waitingText)
                    }
                }

                onReady(isReady)
            }
        )
    }

    fun speak(text: String) {
        val cleanText = text.trim()

        if (cleanText.isEmpty()) return

        if (!isReady) {
            pendingText = cleanText
            return
        }

        applyCurrentSettings()

        textToSpeech?.speak(
            cleanText,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "banti_voice_reply"
        )
    }

    fun stop() {
        textToSpeech?.stop()
        pendingText = null
    }

    fun setLanguage(language: String) {
        prefs.edit()
            .putString("language", language)
            .apply()

        if (isReady) applyCurrentSettings()
    }

    fun setVoiceName(name: String?) {
        prefs.edit()
            .putString(
                "tts_voice_name",
                name?.takeIf { it.isNotBlank() }
            )
            .apply()

        if (isReady) applyCurrentSettings()
    }

    fun setStyle(style: Style) {
        prefs.edit()
            .putString("voice_style", style.name)
            .apply()

        if (isReady) applyCurrentSettings()
    }

    fun setSpeechRate(rate: Float) {
        prefs.edit()
            .putFloat(
                "voice_rate",
                rate.coerceIn(0.80f, 1.20f)
            )
            .apply()

        if (isReady) applyCurrentSettings()
    }

    fun setPitch(pitch: Float) {
        prefs.edit()
            .putFloat(
                "voice_pitch",
                pitch.coerceIn(0.85f, 1.15f)
            )
            .apply()

        if (isReady) applyCurrentSettings()
    }

    fun availableVoices(language: String): List<Voice> {
        if (!isReady) return emptyList()

        val locale = localeFor(language)

        return textToSpeech?.voices
            ?.filter {
                it.locale.language == locale.language
            }
            ?.sortedWith(
                compareByDescending<Voice> { it.quality }
                    .thenBy { it.latency }
                    .thenBy { it.name.lowercase(Locale.ROOT) }
            )
            ?: emptyList()
    }

    fun isReady(): Boolean = isReady

    private fun applyCurrentSettings() {
        val engine = textToSpeech ?: return

        if (!isReady) return

        val language = prefs.getString(
            "language",
            "Hindi"
        ) ?: "Hindi"

        val locale = localeFor(language)

        val languageResult = engine.setLanguage(locale)

        val savedVoiceName = prefs.getString(
            "tts_voice_name",
            null
        )

        val selectedVoice = if (savedVoiceName.isNullOrBlank()) {
            null
        } else {
            engine.voices?.firstOrNull {
                it.name == savedVoiceName &&
                    it.locale.language == locale.language
            }
        }

        if (selectedVoice != null) {
            engine.voice = selectedVoice
        }

        val styleName = prefs.getString(
            "voice_style",
            Style.NATURAL.name
        )

        val style = runCatching {
            Style.valueOf(styleName ?: Style.NATURAL.name)
        }.getOrDefault(Style.NATURAL)

        val styleRate = when (style) {
            Style.SWEET -> 0.94f
            Style.NATURAL -> 1.00f
            Style.PROFESSIONAL -> 0.96f
            Style.EMOTIONAL -> 0.98f
        }

        val stylePitch = when (style) {
            Style.SWEET -> 1.07f
            Style.NATURAL -> 1.00f
            Style.PROFESSIONAL -> 0.98f
            Style.EMOTIONAL -> 1.03f
        }

        val userRate = prefs.getFloat(
            "voice_rate",
            1.0f
        )

        val userPitch = prefs.getFloat(
            "voice_pitch",
            1.0f
        )

        engine.setSpeechRate(
            (styleRate * userRate).coerceIn(0.80f, 1.20f)
        )

        engine.setPitch(
            (stylePitch * userPitch).coerceIn(0.85f, 1.15f)
        )

        if (
            languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.language = Locale.getDefault()
        }
    }

    private fun localeFor(language: String): Locale {
        return when (language) {
            "English" -> Locale.US
            "Multilingual" -> Locale("hi", "IN")
            else -> Locale("hi", "IN")
        }
    }

    fun shutdown() {
        stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isReady = false
    }
}
