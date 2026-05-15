# ViewModel Layer

The ViewModel layer manages UI state and encapsulates business logic.

## Structure
- **`api/`**: Defines the `IAuthViewModel` and `IJobViewModel` interfaces.
- **`impl/`**: Contains the concrete `AuthViewModel` and `JobViewModel` classes.

## Key Logic
- **State Management**: Using `mutableStateOf` to provide reactive updates to the Compose UI.
- **Job Flow**: Handling job creation, fetching nearby jobs (excluding the user's own), and displaying full details.
- **Interest System**: Managing the process of workers expressing interest and providers viewing those interests in real-time.

## Responsibilities
- Preserving UI state during configuration changes.
- Communicating with repositories via their API interfaces.
- Providing a clean, reactive state for the UI to consume.
