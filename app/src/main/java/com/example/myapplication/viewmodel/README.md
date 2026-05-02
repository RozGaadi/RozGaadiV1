# ViewModel Layer

The ViewModel layer manages UI state and encapsulates business logic.

## Structure
- **`api/`**: Defines the `IAuthViewModel` and `IJobViewModel` interfaces, detailing the state and actions available to the UI.
- **`impl/`**: Contains the concrete `AuthViewModel` and `JobViewModel` classes.

## Responsibilities
- Handling user input and updating state.
- Interacting with repositories via their API interfaces.
- Exposing reactive state for the Compose UI.
