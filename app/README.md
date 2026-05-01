# App Module

The `app` module is the primary module of the RozGaadi application. It contains the implementation of the user interface, business logic, and data management.

## Package Structure

- **`com.example.myapplication.model`**: Defines the data models used across the app (e.g., `Job`).
- **`com.example.myapplication.repository`**: Handles data operations and abstracts the data source (Firebase) from the rest of the app.
    - `AuthRepository`: Manages user authentication.
    - `JobRepository`: Manages job-related data in the Firebase Realtime Database.
- **`com.example.myapplication.viewmodel`**: Implements the ViewModel pattern to manage UI-related data and communicate with repositories.
    - `AuthViewModel`: Handles authentication logic for the UI.
    - `JobViewModel`: Handles job listing and management logic.
- **`com.example.myapplication.ui`**: Contains all UI-related code.
    - **`screens/`**: Jetpack Compose screens for different parts of the app.
        - `AuthScreens`: Login and Registration.
        - `DashboardScreens`: Main application dashboard.
        - `ToolScreens` & `MiscScreens`: Supporting features and utility screens.
    - **`theme/`**: Defines the look and feel of the app using Compose Material 3.

## Key Features

- **User Authentication**: Sign in and Sign up using Firebase Auth.
- **Job Management**: View, post, and manage job listings.
- **Real-time Updates**: Uses Firebase Realtime Database for live data.
- **Location Integration**: Integration with Google Play Services for location-aware features.

## How it works

1.  **MainActivity** initializes the app and sets up the navigation.
2.  **ViewModels** are used to provide data to the Compose screens.
3.  **Repositories** act as a single source of truth for data, interacting with Firebase.
4.  The UI is built entirely with **Jetpack Compose**, making it reactive and modern.
