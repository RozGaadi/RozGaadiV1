# RozGaadi

RozGaadi is an Android application designed to help users find jobs. It is built using modern Android development tools including Jetpack Compose and Firebase.

## Project Structure

This project follows a standard multi-module Android project structure (currently with one main application module).

- **`app/`**: The main application module containing the UI, business logic, and data handling.
- **`gradle/`**: Contains the Gradle Wrapper and Version Catalog (`libs.versions.toml`).

## Technologies Used

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Backend**: Firebase (Authentication, Real-time Database, Storage)
- **Test Infrastructure**: JUnit 4 (Unit Tests), Espresso (Instrumented Tests)
- **Code Coverage**: Kotlinx Kover
- **Dependency Management**: Gradle Version Catalog
- **Other Libraries**: Lottie for animations, Play Services Location for location-based features.

## Getting Started
### 1. Standard Setup
1.  Clone the repository.
2.  Open the project in Android Studio (Ladybug or newer recommended).
3.  Add your `google-services.json` file to the `app/` directory.
4.  Sync Gradle and run the application.
   
### 2. Environment Setup
Depending on your operating system, run the following command from the project root to set up the necessary environment variables (like Java Runtime):
- **macOS/Linux**: `source scripts/setup_env.sh`
- **Windows**: `scripts\setup_env.bat`

## Development & Quality Assurance

- **Branch Naming**: Use the `feature/user/branch-name` naming convention for new features (e.g., `feature/shubh/login-ui`).
  - This is enforced via local Git hooks.
- **Compose Previews**: Ensure all Compose previews are working before submitting a PR.
- **Architecture**: Follow the clean architecture principles as implemented in the `app` module.
- **Git Hooks**: Run `./gradlew installGitHooks` manually if hooks aren't working, although they should install automatically on build.

### 🧪 Running Tests
We maintain high quality standards with automated testing. Ensure all tests pass before pushing code:
- **Unit Tests**: `./gradlew test` (or `./gradlew :app:testDebugUnitTest`)
- **Instrumented Tests**: `./gradlew connectedDebugAndroidTest` (requires a connected device or emulator)

### 📊 Code Coverage
To generate a detailed HTML coverage report on your machine:
```bash
./gradlew koverHtmlReportDebug
```
The report will be available at: `app/build/reports/kover/htmlDebug/index.html`

### ⚡ Build Optimizations
The project is configured with the following Gradle optimizations for faster developer cycles:
- **Configuration Cache**: Enabled to skip the configuration phase when no build scripts have changed.
- **Build Caching**: Enabled to reuse task outputs from previous builds.
- **Parallel Execution**: Enabled to run tasks in parallel across multiple CPU cores.

> **Note**: We aim for high code coverage on all new business logic in ViewModels and Models to ensure stability and reliability.
