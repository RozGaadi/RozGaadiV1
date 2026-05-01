# ViewModel Layer

This package contains the ViewModels that manage UI state and handle user interactions.

## Key Classes
- **`AuthViewModel.kt`**: Manages the state for authentication screens and interacts with `AuthRepository`.
- **`JobViewModel.kt`**: Manages the state for job listings and interactions with `JobRepository`.

## Responsibilities
- Preserving UI state during configuration changes.
- Communicating with Repositories to fetch or update data.
- Exposing State (using `StateFlow` or `MutableState`) for the UI to observe.
