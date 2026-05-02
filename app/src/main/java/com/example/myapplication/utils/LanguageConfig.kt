package com.example.myapplication.utils

data class Language(
    val name: String,
    val nativeName: String,
    val code: String,
    val description: String,
    val nativeDescription: String
)

object LanguageConfig {
    val supportedLanguages = listOf(
        Language(
            name = "English",
            nativeName = "English",
            code = "en",
            description = "Apply for work in English",
            nativeDescription = "Apply for work in English"
        ),
        Language(
            name = "Hindi",
            nativeName = "हिंदी",
            code = "hi",
            description = "Apply for work in Hindi",
            nativeDescription = "काम के लिए हिंदी में आवेदन करें"
        )
        // Add more languages here easily:
        // Language(name = "Spanish", nativeName = "Español", code = "es", ...)
    )
}
