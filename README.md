# UniTask

**UniTask** is an Android academic planner for university students: one place to see today's classes, track study tasks and follow the weekly schedule.

Built with **Kotlin** and **Jetpack Compose** (Material 3), structured with the **MVVM** pattern.

## Features

- **Home dashboard**: today's classes, today's tasks and a progress card showing how many tasks are done.
- **Tasks**: add a task with a time (time picker dialog), mark it as completed, delete it.
- **Classes**: add a class with subject, day, time and room; delete it.
- **Weekly schedule**: switch between days of the week to see that day's classes.
- **Navigation**: bottom navigation bar between screens, system Back button handled with `BackHandler`.
- **Design system**: shared Material 3 theme (colors, typography, spacing), light and dark mode, 48dp minimum touch targets for accessibility.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Architecture | MVVM: `ViewModel` (lifecycle-viewmodel-compose) + repository |
| Build | Gradle (Kotlin DSL), version catalog `libs.versions.toml` |
| Tooling | Android Studio, Compose Previews |

## Project structure

```
Uni/UniTask/app/src/main/java/com/example/unitask/
├── MainActivity.kt          # entry point
├── data/
│   ├── model/               # TaskItem, ClassItem, NavItem
│   └── repository/          # TaskRepository: initial data, creating items
├── viewmodel/               # MainViewModel: UI state and actions
└── ui/
    ├── screens/             # Home, Dashboard, Tasks, Classes, Schedule
    ├── components/          # dialogs, cards, navigation bar, header, ...
    └── theme/               # Color, Type, Spacing, Theme
```

## How to run

1. Clone the repository:
   ```
   git clone https://github.com/Aiba1/UniTask.git
   ```
2. Open the `Uni/UniTask` folder in Android Studio.
3. Wait for the Gradle sync to finish.
4. Start an emulator or connect an Android device and press **Run**.

## Current limitations

Data is kept in memory, so tasks and classes reset when the app is closed.

## Roadmap

- [ ] Save data locally with a Room database
- [ ] Deadline reminders with local notifications
- [ ] Edit existing tasks and classes
- [ ] Filter tasks by subject or status

## AI usage

How AI tools were used while building the app, and what had to be corrected by hand, is described in [`AI_USAGE.md`](Uni/UniTask/AI_USAGE.md).
