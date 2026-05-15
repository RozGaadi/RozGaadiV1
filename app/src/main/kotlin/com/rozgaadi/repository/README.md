# Repository Layer

The Repository layer manages data synchronization between the app and external data sources (Firebase).

## Structure
- **`api/`**: Contains interfaces (`AuthRepository`, `JobRepository`) that define how the app interacts with data.
- **`impl/`**: Contains concrete implementations like `FirebaseAuthRepository` and `FirebaseJobRepository`.

## Key Responsibilities
- **Authentication**: Managing user accounts and profiles.
- **Jobs**: CRUD operations for job postings, including city-based filtering.
- **Applications**: Managing the "Interest" flow where workers apply for jobs and providers retrieve those applications.

## Extensibility
To change the data source (e.g., from Firebase to a REST API), simply create a new implementation in `impl/` that satisfies the interface in `api/`.
