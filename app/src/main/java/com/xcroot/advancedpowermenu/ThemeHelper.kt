package com.xcroot.advancedpowermenu

import androidx.appcompat.app.AppCompatDelegate

/**
 * Handles the three supported visual themes:
 *  - Light
 *  - Dark
 *  - Monochrome (dark base, grayscale accents)
 */
object ThemeHelper {

    const val THEME_LIGHT = 0
    const val THEME_DARK = 1
    const val THEME_MONOCHROME = 2

    fun apply(theme: Int) {
        when (theme) {
            THEME_LIGHT -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
            else -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        }
    }

    fun isMonochrome(theme: Int) = theme == THEME_MONOCHROME
}
