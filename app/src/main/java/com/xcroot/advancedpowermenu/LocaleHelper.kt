package com.xcroot.advancedpowermenu

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Applies the user-selected language (en / tr / ru) at Context level so the
 * whole app is localized. New languages can be added simply by shipping a new
 * values-xx/strings.xml folder and adding the code here / in the UI list.
 */
object LocaleHelper {

    val supported = listOf("en", "tr", "ru")

    fun wrap(context: Context): Context {
        val lang = Prefs(context).language
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
