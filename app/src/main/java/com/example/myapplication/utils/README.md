# Utilities Layer

This package contains helper classes and configuration for application-wide features.

## Locale Management

- **`LocaleHelper.kt`**: Handles runtime language switching by wrapping the context with the selected locale.
- **`LanguageConfig.kt`**: A central configuration file that defines which languages the app supports.

### How to add a new Language:
1.  **Add Strings**: Create a new `values-xx/strings.xml` file (e.g., `values-es/strings.xml` for Spanish) and translate all strings from the default `strings.xml`.
2.  **Register Language**: Add a new `Language` object to the `supportedLanguages` list in `LanguageConfig.kt`.
    ```kotlin
    Language(
        name = "Spanish",
        nativeName = "Español",
        code = "es",
        description = "Apply for work in Spanish",
        nativeDescription = "Solicitar trabajo en español"
    )
    ```
3.  **App Update**: The app will automatically show the new language in the selection screen and profile settings.
