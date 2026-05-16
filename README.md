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
5.  **Run Configuration**: Ensure the dropdown in the top toolbar is set to **`app`** (green Android icon). If you don't see it, I've added a shared configuration in `.idea/runConfigurations/app.xml`.

### 2. Environment Setup
Depending on your operating system, run the following command from the project root to set up the necessary environment variables (like Java Runtime):
- **macOS/Linux**: `source scripts/setup_env.sh`
- **Windows**: `scripts\setup_env.bat`

## Development & Quality Assurance

- **Branch Naming**: Use the `feature/user/branch-name` naming convention for new features (e.g., `feature/shubh/login-ui`).
  - This is enforced via local Git hooks.
- **Compose Previews**: Ensure all Compose previews are working before submitting a PR.
- **Architecture**: Follow the clean architecture principles as implemented in the `app` module.
- **Git Hooks**: Automatically sync project and enforce naming conventions. Run `./gradlew installGitHooks` manually if hooks aren't working.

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

## Build Variants & APK Generation

We use a custom Gradle task to simplify building and analyzing APK sizes.

### 🛠️ Build Task: `buildAndReport`
Usage: `./gradlew buildAndReport -Pvariant=[debug|release] [options]`

| Build Type | Command | Purpose | R8 (Minified) | Signed |
| :--- | :--- | :--- | :---: | :---: |
| **Standard Debug** | `./gradlew buildAndReport -Pvariant=debug` | Daily development and debugging. | ❌ No | ✅ Yes (Debug Key) |
| **Minified Debug** | `./gradlew buildAndReport -Pvariant=debug -PminifyDebug=true` | Testing R8/ProGuard rules on a local device. | ✅ Yes | ✅ Yes (Debug Key) |
| **Release** | `./gradlew buildAndReport -Pvariant=release` | Production-ready, optimized build. | ✅ Yes | ✅ Yes (Debug Key*) |

*Note: The Release build is currently configured to sign with the debug key for easy internal testing. Production signing requires a separate keystore configuration.*

### 📦 Why Use Release Build?
The Release build utilizes **R8** code shrinking, optimization, and obfuscation, along with resource shrinking. 
- **Debug Build Size**: ~27 MB
- **Release Build Size**: ~4.5 MB (~83% reduction)

> **Note**: We aim for high code coverage on all new business logic in ViewModels and Models to ensure stability and reliability.
