package com.rozgaadi.ui.utils

import android.util.Log
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

object TranslationUtils {
    private const val TAG = "TranslationUtils"

    private val englishToHindiOptions = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.ENGLISH)
        .setTargetLanguage(TranslateLanguage.HINDI)
        .build()

    private val englishToHindiTranslator = Translation.getClient(englishToHindiOptions)

    private var isHindiModelDownloaded = false

    suspend fun translateToHindi(text: String): String {
        if (text.isBlank()) return text
        
        return try {
            ensureModelDownloaded()
            englishToHindiTranslator.translate(text).await()
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed: ${e.message}")
            text // Fallback to original text
        }
    }

    private suspend fun ensureModelDownloaded() {
        if (!isHindiModelDownloaded) {
            val conditions = DownloadConditions.Builder()
                .requireWifi()
                .build()
            englishToHindiTranslator.downloadModelIfNeeded(conditions).await()
            isHindiModelDownloaded = true
        }
    }
}
