# Repository Layer

The Repository layer manages data synchronization between the app and external data sources.

## Structure
- **`api/`**: Contains interfaces (`AuthRepository`, `JobRepository`) that define how the app interacts with data.
- **`impl/`**: Contains concrete implementations like `FirebaseAuthRepository` and `FirebaseJobRepository`.

## Extensibility
To change the data source (e.g., from Firebase to a REST API), simply create a new implementation in `impl/` that satisfies the interface in `api/`.
