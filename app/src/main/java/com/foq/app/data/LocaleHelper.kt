package com.foq.app.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Applies the in-app language (ar / en) independent of the device language. */
object LocaleHelper {
    fun defaultLanguage(): String = if (Locale.getDefault().language == "en") "en" else "ar"

    fun language(context: Context): String =
        context.getSharedPreferences(FoqStore.PREFS, Context.MODE_PRIVATE)
            .getString(FoqStore.KEY_LANG, null) ?: defaultLanguage()

    fun wrap(context: Context): Context {
        val locale = Locale.forLanguageTag(language(context))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
