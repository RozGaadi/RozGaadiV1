# App Module

The `app` module is the primary module of the RozGaadi application. It follows a clean architecture approach with a clear separation between abstractions and implementations.

## Package Structure

- **`com.example.myapplication.model`**:
    - `api/`: Interfaces for data models (e.g., `IJob`).
    - `impl/`: Concrete data classes and factories (e.g., `Job`, `JobFactory`).
- **`com.example.myapplication.repository`**:
    - `api/`: Repository interfaces defining the contract for data operations.
    - `impl/`: Firebase-backed implementations of the repositories.
- **`com.example.myapplication.viewmodel`**:
    - `api/`: Interfaces for ViewModels defining UI state and user actions.
    - `impl/`: Concrete ViewModel implementations managing UI logic.
- **`com.example.myapplication.ui`**: Contains all UI-related code using Jetpack Compose.
    - `screens/`: Individual Composable screens.
    - `theme/`: Application's look and feel (Material 3).

## Key Features

- **User Authentication**: Firebase-backed login and registration.
- **Job Management**: Extensible job system (Farming, Electrician, Construction, etc.).
- **Real-time Updates**: Live data synchronization using Firebase.
- **Location Integration**: Location-aware job searching.

## Architecture

The project uses a **layered architecture** with a focus on **extensibility**:
1.  **UI Layer** communicates only with **ViewModel APIs**.
2.  **ViewModel Layer** interacts with **Repository APIs**.
3.  **Implementations** are swapped or updated in the `impl` packages without affecting the rest of the system.
