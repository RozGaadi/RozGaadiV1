# UI Layer

The UI layer is responsible for the visual representation of the app and user interaction, built using Jetpack Compose.

## Structure
- **`components/`**: Reusable UI atoms and molecules (e.g., `RoleCard`, `ServiceCard`). These are the building blocks of the UI.
- **`screens/`**:
    - **`api/` (Stateless)**: Definitions of screens that only take data and callbacks. They have no dependency on ViewModels, making them highly extensible and testable.
    - **`impl/` (Stateful)**: Implementations that connect the stateless screens to specific ViewModels or state providers.
- **`theme/`**: The Design System, defining colors, typography, and shapes.

## Scaling & Extensibility
1.  **Atomic Design**: Changes to a component in `components/` reflect everywhere, ensuring brand consistency.
2.  **State Hoisting**: By separating UI from logic (api/ vs impl/), we can swap out the logic (e.g., for A/B testing) without rewriting the UI code.
3.  **Theming**: The implementation-agnostic theme allows for easy addition of Dark Mode or white-labeling.
