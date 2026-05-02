package com.example.myapplication.utils

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.os.Build
import java.util.Locale

object LocaleHelper {
    private const val PREFS_NAME = "rozgaadi_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    fun setLocale(context: Context, language: String): Context {
        persist(context, language)
        return updateResources(context, language)
    }

    fun getLocale(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, "") ?: ""
    }

    private fun persist(context: Context, language: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
    }

    private fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)

        return context.createConfigurationContext(configuration)
    }

    fun wrap(context: Context): ContextWrapper {
        val language = getLocale(context)
        if (language.isEmpty()) return ContextWrapper(context)
        
        val locale = Locale(language)
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        val resContext = context.createConfigurationContext(configuration)
        return ContextWrapper(resContext)
    }
}
