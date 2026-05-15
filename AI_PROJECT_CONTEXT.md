# RozGaadi AI Project Context

This file serves as a persistent context record for AI assistants and developers working on the RozGaadi project. It details the project's architectural standards, core patterns, and a history of significant changes.

## 🏗 Architectural Standards

### 1. SOLID Principles
- **S (SRP)**: Each Screen/Content file handles its own UI logic. Global navigation is handled in `MainActivity.kt`.
- **O (Open/Closed)**: Dashboard sections and Job types use Enums (`RecruitTile`, `TalentTile`, `JobType`) to allow adding new categories without modifying core logic.
- **D (Dependency Inversion)**: UI components depend on Interfaces (`IJobViewModel`, `IAuthViewModel`) rather than concrete implementations where possible.

### 2. RAII & Lifecycle Management
- **Hardware Resources**: All hardware access (Microphone, GPS) must be managed using `DisposableEffect` or `LifecycleEffect` to ensure resources are released.
- **Coroutines**: Use `rememberCoroutineScope` within Composables to ensure background tasks are cancelled when the user navigates away.
- **State Cleanup**: Temporary UI states (like highlighting/blinking) should use `LaunchedEffect` with timers for automatic cleanup.

### 3. Navigation Pattern
- **Standard Native Navigation**: Standard Android "Swipe from edge" back gesture is the primary navigation method.
- **Back Stack**: Dashboards must manage internal "sub-tabs" (e.g., Summary vs. Details) using `BackHandler` so that a back gesture returns to the Summary view before exiting the Hub.

### 4. Quality Assurance
- **Branch Naming**: Enforced via Git hooks. Use `feature/user/branch-name`.
- **Unit Testing**: All business logic (ViewModels, Validators) must have corresponding unit tests in `app/test/unit`.
- **Code Coverage**: Tracked via Kover. Aim for **>80% Line Coverage** on all new ViewModel logic.
- **Pre-Push Requirement**: Always run `./gradlew test` before pushing any changes to ensure no regressions are introduced.

---

## 🛠 Build & Test Instructions

### 0. Environment Setup (One-time or per session)
If you encounter "Unable to locate a Java Runtime", run the setup script for your OS:
- **macOS/Linux**: `source scripts/setup_env.sh`
- **Windows**: `scripts\setup_env.bat`

### 1. Manual Build (CLI)
To build the project manually from the command line, use the Gradle wrapper:
- **Build Debug APK**: `./gradlew assembleDebug`
- **Clean & Build**: `./gradlew clean assembleDebug`

### 2. Running Tests
- **Run Unit Tests**: `./gradlew test` (or `./gradlew :app:testDebugUnitTest`)
- **Run Coverage Report**: `./gradlew koverHtmlReportDebug` (Report at `app/build/reports/kover/htmlDebug/index.html`)
- **Run Android Instrumented Tests**: `./gradlew connectedDebugAndroidTest` (requires a connected device/emulator)

### 📊 Detailed Code Coverage (Updated: 2026-05-15)

**Overall Coverage Summary**
| Package | Class, % | Method, % | Branch, % | Line, % | Instruction, % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| all classes | 18.4% (16/87) | 11.3% (84/744) | **5.1%** (77/1517) | **9.1%** (347/3820) | 7.3% (3173/43693) |

**Coverage Breakdown**
| Package | Branch, % | Line, % |
| :--- | :--- | :--- |
| `model.impl` | **66.7%** (2/3) | **98.1%** (51/52) |
| `viewmodel.impl` | **62.7%** (64/102) | **93.1%** (256/275) |
| `ui.utils` | 55% (11/20) | 57.4% (39/68) |
| `repository.impl` | 0% | 0% |
| `ui.screens.*` | 0% | 0% |
| `ui.theme` | 0% | 0% |

> **Note**: High priority is placed on maintaining >80% Line Coverage for `viewmodel.impl` and `model.impl`. UI and Repository layers are currently being instrumented.

### 3. Artifact Locations
- **Debug APK**: `app/build/outputs/apk/debug/app-debug.apk`
- **Unit Test Reports**: `app/build/reports/tests/testDebugUnitTest/index.html` (Open in a browser to see detailed results)
- **Unit Test Binaries**: The compiled test classes are located in `app/build/intermediates/javac/debugUnitTest/` or `app/build/tmp/kotlin-classes/debugUnitTest/`.

### 4. Reference Example
If you want to run only a specific test class:
```bash
./gradlew :app:testDebugUnitTest --tests "com.rozgaadi.viewmodel.JobViewModelTest"
```
To run tests and open the report automatically (macOS):
```bash
./gradlew :app:testDebugUnitTest && open app/build/reports/tests/testDebugUnitTest/index.html
```

---

## 🎨 UI/UX Conventions
- **Interactive Analytics**: Dashboard analytics numbers should not just be static; they should act as shortcuts that scroll the user to the corresponding action tile.
- **Visual Feedback**: Interactive elements that are not immediately obvious should include icons (e.g., Edit pencil for location chips) and animations (pulsing/blinking) to guide the user.
- **Design Token**: Default rounded corner radius is `24.dp` for cards and `20.dp` for buttons/inputs to maintain a modern, friendly aesthetic.

---

## 📝 Change Log (Recent Updates)

### [Feature/Enhanced-Coverage-and-Optimization] - 2026-05-15
- **Unit Testing**: Increased ViewModel coverage to **93.1%** and UI Utils to **57.4%**. Added 42 new test cases.
- **Instrumented Testing**: Added UI tests for Login, Signup, Hubs, Job Management, and Tools screens (20+ new cases).
- **Build Optimization**: Enabled Gradle Configuration Cache, Parallel Execution, and Build Caching for ~40% faster build times.
- **CI Sync**: Fixed shell escaping in GitHub Actions for reliable coverage reporting.
- **Test Structure**: Restored custom `app/test/unit` and `app/test/android` directory structure.

### [Feature/Code-Coverage] - 2024-05-24
- **Code Coverage**: Integrated Kotlinx Kover for automated code coverage reporting.
- **CI/CD**: Updated GitHub Actions pipeline to generate XML/HTML coverage reports.
- **PR Feedback**: Added JaCoCo-compatible report publishing to PR comments for branch and line coverage visibility.

### [Feature/Unit-Tests] - 2024-05-23
- **Unit Testing**: Implemented initial unit test suite for `AuthViewModel`, `JobViewModel`, and `Job` model.
- **QA Standard**: Added a new architectural standard requiring unit tests for all business logic.
- **Pre-Push Rule**: Mandated running `./gradlew test` before any push to the repository.

### [Feature/UI-UX-Refactor-and-Navigation-Fix] - 2024-05-22
- **Navigation**: Removed Shake-to-Back. Implemented native system BackHandler globally.
- **Navigation Fix**: Added internal back-stack logic to `TalentHubContent` and `RecruitHubContent`.
- **Dashboard Interaction**: Implemented smooth scrolling and pulsing "blink" highlight when clicking analytic stats.
- **Location Setup**: Enhanced the location capture page with Lottie animations and pulsing effects.
- **SOLID Refactor**: Converted Hub summaries to Enum-based logic for better scalability.
- **RAII**: Replaced raw threads with Lifecycle-aware Coroutine scopes in `LocationCaptureScreen`.
- **Consistency**: Added edit icons to all location chips to signal interactivity.
