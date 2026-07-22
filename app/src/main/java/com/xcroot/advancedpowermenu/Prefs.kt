package com.xcroot.advancedpowermenu

import android.content.Context

/**
 * Lightweight SharedPreferences wrapper that stores every user customization
 * (theme, language, accent color and which power actions are enabled).
 */
class Prefs(context: Context) {

    private val sp = (context.applicationContext ?: context)
        .getSharedPreferences("apm_prefs", Context.MODE_PRIVATE)

    // ---- Theme ---------------------------------------------------------
    var theme: Int
        get() = sp.getInt(KEY_THEME, ThemeHelper.THEME_DARK)
        set(value) = sp.edit().putInt(KEY_THEME, value).apply()

    // ---- Language ------------------------------------------------------
    var language: String
        get() = sp.getString(KEY_LANG, "en") ?: "en"
        set(value) = sp.edit().putString(KEY_LANG, value).apply()

    // ---- Accent color --------------------------------------------------
    var accent: Int
        get() = sp.getInt(KEY_ACCENT, 0xFF4CAF50.toInt())
        set(value) = sp.edit().putInt(KEY_ACCENT, value).apply()

    // ---- Haptics -------------------------------------------------------
    var haptics: Boolean
        get() = sp.getBoolean(KEY_HAPTICS, true)
        set(value) = sp.edit().putBoolean(KEY_HAPTICS, value).apply()

    // ---- Per-action enable flags --------------------------------------
    fun isActionEnabled(id: String): Boolean =
        sp.getBoolean(KEY_ACTION_PREFIX + id, true)

    fun setActionEnabled(id: String, enabled: Boolean) =
        sp.edit().putBoolean(KEY_ACTION_PREFIX + id, enabled).apply()

    companion object {
        private const val KEY_THEME = "theme"
        private const val KEY_LANG = "language"
        private const val KEY_ACCENT = "accent"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_ACTION_PREFIX = "action_"
    }
}
