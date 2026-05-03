# RozGaadi

RozGaadi is an Android application designed to help users find jobs. It is built using modern Android development tools including Jetpack Compose and Firebase.

## Project Structure

This project follows a standard multi-module Android project structure (currently with one main application module).

- **`app/`**: The main application module containing the UI, business logic, and data handling.
- **`gradle/`**: Contains the Gradle Wrapper and Version Catalog (`libs.versions.toml`).

## Technologies Used

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Animations**: Compose Animation (Smooth transitions, interactive cards)
- **Backend**: Firebase (Authentication, Real-time Database, Storage)
- **Dependency Management**: Gradle Version Catalog
- **Other Libraries**: Lottie for animations, Play Services Location for location-based features.

## Getting Started

1.  Clone the repository.
2.  Open the project in Android Studio (Ladybug or newer recommended).
3.  Add your `google-services.json` file to the `app/` directory.
4.  Sync Gradle and run the application.

## Development

- Use the `feature/user/` branch naming convention for new features.
- Ensure all Compose previews are working before submitting a PR.
- Follow the clean architecture principles as implemented in the `app` module.
- Every major change should be accompanied by an update to the relevant README files.
