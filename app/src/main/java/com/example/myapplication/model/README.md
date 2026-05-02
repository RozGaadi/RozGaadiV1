# Model Layer

This layer defines the data structures used by the application, separated into contracts and implementations.

## Structure
- **`api/`**: Contains interfaces like `IJob` that define the essential properties of data entities.
- **`impl/`**: Contains the concrete `Job` class and its specialized subclasses (`FarmingJob`, `ElectricianJob`, etc.).

## Job Extensibility
New job types can be added by:
1.  Creating a new class in `impl/` that extends `Job`.
2.  Updating the `JobFactory` in `impl/Job.kt` to include the new type.
