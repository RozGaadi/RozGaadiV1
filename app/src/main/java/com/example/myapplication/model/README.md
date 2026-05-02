# Model Layer

This layer defines the data structures used by the application, separated into contracts and implementations.

## Structure
- **`api/`**: Contains interfaces like `IJob` that define the essential properties of data entities.
- **`impl/`**: Contains the concrete `Job` class, its specialized subclasses, and `JobApplication`.

## Key Entities
- **`Job`**: The base class for all work opportunities. Includes fields for title, description, address, requirements, and provider contact.
- **`JobApplication`**: Tracks interest from workers for specific jobs, enabling providers to see who wants to work.

## Job Extensibility
New job types can be added by:
1.  Creating a new class in `impl/` that extends `Job`.
2.  Updating the `JobFactory` in `impl/Job.kt` to include the new type.
