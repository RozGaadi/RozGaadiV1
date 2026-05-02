# UI Layer

The UI layer is responsible for the visual representation of the app and user interaction, built using Jetpack Compose.

## Structure
- **`components/`**: Reusable UI atoms like `RoleCard` and `ServiceCard`.
- **`screens/`**:
    - **`api/` (Stateless)**: Definitions of screens that only take data and callbacks.
    - **`impl/` (Stateful Implementation)**: The actual layout logic for the screens.
    - **`DashboardScreens.kt`**: The stateful wrapper connecting logic to the UI.

## Navigation Flow
1. **Authentication**: Login/Signup.
2. **Location**: Mandatory city capture on every login.
3. **Dashboard**: Role-based selection (Worker/Provider) with a personalized welcome header.
4. **Profile**: Dedicated screen for viewing account info (Email, City) and logging out.
5. **Job Search**: Workers view nearby jobs and click to see full details (including address and contact).
5. **Interest**: Workers click "Interested" to notify the provider.
6. **Provider Management**: Providers see interested workers directly on their job cards.

## Scaling & Extensibility
1.  **Atomic Design**: Centralized components ensure consistency.
2.  **State Hoisting**: Separation of UI and logic (api vs impl) allows for easy UI testing and swapping.
