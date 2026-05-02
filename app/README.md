# App Module

The `app` module is the primary module of the RozGaadi application. It follows a clean architecture approach with a clear separation between abstractions and implementations.

## Package Structure

- **`com.example.myapplication.model`**:
    - `api/`: Interfaces for data models (e.g., `IJob`).
    - `impl/`: Concrete data classes and factories (e.g., `Job`, `JobFactory`, `JobApplication`).
- **`com.example.myapplication.repository`**:
    - `api/`: Repository interfaces defining the contract for data operations (Jobs, Authentication, Applications).
    - `impl/`: Firebase-backed implementations of the repositories.
- **`com.example.myapplication.viewmodel`**:
    - `api/`: Interfaces for ViewModels defining UI state and user actions.
    - `impl/`: Concrete ViewModel implementations managing UI logic, including Job Details and Interest flow.
- **`com.example.myapplication.ui`**: Contains all UI-related code using Jetpack Compose.
    - `components/`: Reusable UI building blocks like `RoleCard` and `ServiceCard` with interactive animations.
    - `screens/`: Individual Composable screens separated into Stateless (api) and Stateful (impl).
    - `theme/`: Application's look and feel (Material 3).

## Key Features

- **User Authentication**: Firebase-backed login and registration with an enhanced, interactive UI.
- **Profile Management**: Dedicated Profile screen for user details and account actions.
- **Job Management**: Extensible job system (Farming, Electrician, Construction, etc.) with detailed address and requirements.
- **Interest System**: Workers can express interest in jobs, and providers see a live list of applicants on their dashboard with smooth animations.
- **Real-time Updates**: Live data synchronization using Firebase.
- **Location Integration**: Location-aware job searching (City-based) with a clean detection UI.

## Architecture

The project uses a **layered architecture** with a focus on **extensibility**:
1.  **UI Layer** communicates only with **ViewModel APIs**.
2.  **ViewModel Layer** interacts with **Repository APIs**.
3.  **Implementations** are swapped or updated in the `impl` packages without affecting the rest of the system.
4.  **Animations**: Uses Jetpack Compose `AnimatedContent` and `AnimatedVisibility` for smooth screen transitions.
