
package com.banti.ai

import android.content.Context
import android.graphics.Color

data class BantiTheme(
    val name: String,
    val background: Int,
    val surface: Int,
    val accent: Int,
    val secondary: Int,
    val text: Int,
    val avatarOutfit: String
)

object ThemeManager {

    private const val PREFS = "BANTI_SETTINGS"
    private const val THEME_KEY = "theme"

    fun getSelectedTheme(context: Context): BantiTheme {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val selected = prefs.getString(
            THEME_KEY,
            "Neon Purple"
        ) ?: "Neon Purple"

        return getTheme(selected)
    }

    fun getTheme(name: String): BantiTheme {

        return when (name) {

            "Luxury Gold" -> BantiTheme(
                name = name,
                background = Color.rgb(18, 14, 8),
                surface = Color.rgb(43, 32, 17),
                accent = Color.rgb(255, 190, 65),
                secondary = Color.rgb(184, 130, 35),
                text = Color.WHITE,
                avatarOutfit = "GOLD"
            )

            "Neon Purple" -> BantiTheme(
                name = name,
                background = Color.rgb(12, 10, 25),
                surface = Color.rgb(35, 24, 55),
                accent = Color.rgb(180, 65, 255),
                secondary = Color.rgb(0, 225, 255),
                text = Color.WHITE,
                avatarOutfit = "PURPLE"
            )

            "Pure White" -> BantiTheme(
                name = name,
                background = Color.rgb(245, 247, 252),
                surface = Color.WHITE,
                accent = Color.rgb(80, 100, 190),
                secondary = Color.rgb(50, 170, 190),
                text = Color.rgb(25, 28, 40),
                avatarOutfit = "WHITE"
            )

            "Dark Red" -> BantiTheme(
                name = name,
                background = Color.rgb(22, 7, 12),
                surface = Color.rgb(48, 16, 25),
                accent = Color.rgb(255, 55, 85),
                secondary = Color.rgb(180, 30, 55),
                text = Color.WHITE,
                avatarOutfit = "RED"
            )

            "Glass Cyan" -> BantiTheme(
                name = name,
                background = Color.rgb(5, 20, 28),
                surface = Color.rgb(15, 43, 55),
                accent = Color.rgb(0, 235, 255),
                secondary = Color.rgb(35, 170, 210),
                text = Color.WHITE,
                avatarOutfit = "CYAN"
            )

            "Love Pink" -> BantiTheme(
                name = name,
                background = Color.rgb(30, 10, 24),
                surface = Color.rgb(58, 22, 46),
                accent = Color.rgb(255, 90, 180),
                secondary = Color.rgb(210, 65, 140),
                text = Color.WHITE,
                avatarOutfit = "PINK"
            )

            else -> getTheme("Neon Purple")
        }
    }

    fun getAvailableThemes(): List<String> {
        return listOf(
            "Luxury Gold",
            "Neon Purple",
            "Pure White",
            "Dark Red",
            "Glass Cyan",
            "Love Pink"
        )
    }
}
