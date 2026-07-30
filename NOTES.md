# Expense Tracker - Implementation Notes (Java)

## Architectural Decisions

### 1. Data Storage
- **Choice**: In-memory repository managed by `ExpenseViewModel` with `LiveData`.
- **Reasoning**: As per the prompt, an in-memory repository is acceptable for time-constrained scenarios. It provides a clean reactive architecture.

### 2. Responsive Layout
- **Mechanism**: Resource-qualified layout files (`layout/`, `layout-land/`, `layout-sw600dp/`).
- **Implementation**: 
    - `activity_main.xml` in `layout/` uses a single `FrameLayout` for navigation.
    - `activity_main.xml` in `layout-land/` and `layout-sw600dp/` uses a `LinearLayout` with two `FrameLayout` panes (1:2 weight ratio).
    - The `MainActivity` and `ListFragment` check for the presence of `R.id.detail_container` to determine the layout mode.

### 3. Rotation & Selection Survival
- **Mechanism**: `ViewModel` with `SavedStateHandle`.
- **Implementation**: 
    - The `ExpenseViewModel` stores the selected expense ID in its `SavedStateHandle`.
    - On rotation, the `ViewModel` survives, and it restores the selection state from the handle.
    - `ListFragment` and `DetailFragment` observe the selection state to update the UI.

### 4. Fragment Reuse
- **Implementation**: `ListFragment` and `DetailFragment` are used in both single-pane and two-pane configurations.

### 5. Language
- **Choice**: **Java**.
- **Reasoning**: Re-implemented from Kotlin to Java as per user request. Used standard `Parcelable` implementation for `Expense` model.
