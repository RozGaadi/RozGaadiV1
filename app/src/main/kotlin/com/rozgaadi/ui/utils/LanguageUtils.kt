package com.rozgaadi.ui.utils

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LanguageUtils {
    
    fun setAppLocale(context: Context, languageCode: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales = 
                LocaleList.forLanguageTags(languageCode)
        } else {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
        
        // Also save to preferences for persistence
        PreferencesManager(context).saveLanguage(languageCode)
    }

    fun getAppLocale(context: Context): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags().ifBlank { "en" }
        } else {
            AppCompatDelegate.getApplicationLocales().toLanguageTags().ifBlank { "en" }
        }
    }
    
    fun applySavedLocale(context: Context) {
        val prefs = PreferencesManager(context)
        val savedLang = prefs.getLanguage()
        val currentLang = getAppLocale(context)
        
        if (!prefs.isLanguageSet()) {
            val config = context.resources.configuration
            val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                config.locales.get(0)
            } else {
                @Suppress("DEPRECATION")
                config.locale
            }
            
            if (systemLocale?.language == "hi") {
                setAppLocale(context, "hi")
                return
            }
        }

        if (savedLang != currentLang) {
            setAppLocale(context, savedLang)
        }
    }
}
