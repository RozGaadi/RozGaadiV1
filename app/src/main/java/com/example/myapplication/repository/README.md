# Repository Layer

The Repository layer acts as a mediator between the data sources (Firebase) and the ViewModels.

## Key Classes
- **`AuthRepository.kt`**: Handles all Firebase Authentication logic (Login, Sign Up, Sign Out).
- **`JobRepository.kt`**: Manages CRUD operations for job listings in the Firebase Realtime Database.

## Responsibilities
- Abstracting data sources from the rest of the app.
- Handling data persistence and retrieval logic.
- Providing a clean API for the ViewModels to consume.
