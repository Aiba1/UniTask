# UniTask

UniTask is a study organizer for university students. It keeps tasks and the class schedule in one place, shows the progress of the day, and helps to find books and libraries for studying. Data is synchronized through Firebase, and the app stays useful without an internet connection.

## Features

- Sign up and sign in with email and password
- Tasks: create, view, edit, complete and delete
- Classes and a schedule by day of the week
- Dashboard with daily progress, tasks and classes
- Book recommendations by topic, cached for offline use
- Libraries within 5 km of the user
- Push notifications
- Light, dark and system themes; the choice is saved
- Loading, empty and error states with Retry

## Demo

- Video: **TODO: add the link**
- APK: **TODO: add the link to the GitHub Release with `app-debug.apk`**

## Screenshots

| Sign in | Dashboard | Tasks |
|---|---|---|
| ![Sign in](docs/screenshots/login.png) | ![Dashboard](docs/screenshots/dashboard.png) | ![Tasks](docs/screenshots/tasks.png) |

| Task details | Schedule | Dark theme |
|---|---|---|
| ![Task details](docs/screenshots/task_detail.png) | ![Schedule](docs/screenshots/schedule.png) | ![Dark theme](docs/screenshots/dashboard_dark.png) |

## Setup

Requirements: Android Studio with support for Android Gradle Plugin 9.4, and a device or emulator with Android 7.0 (API 24) or newer and Google Play services.

1. Clone the repository and open the `Uni/UniTask` folder in Android Studio.
2. Create a project in the [Firebase Console](https://console.firebase.google.com/) and add an Android app with the package name `com.example.unitask`.
3. Download `google-services.json` and put it into `app/`, replacing the existing file.
4. In **Authentication → Sign-in method**, enable **Email/Password**.
5. Create a **Firestore Database**, open its **Rules** tab, paste the contents of [firestore.rules](firestore.rules) and publish them.
6. Run the app from Android Studio or build the APK:

   ```bash
   ./gradlew assembleDebug
   ```

   The APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

### APIs

Neither of them needs a key.

| API | Used for |
|---|---|
| [OpenLibrary Search](https://openlibrary.org/dev/docs/api/search) | Book recommendations |
| [Overpass (OpenStreetMap)](https://wiki.openstreetmap.org/wiki/Overpass_API) | Nearby libraries |

### Tests

```bash
./gradlew testDebugUnitTest          # unit tests
./gradlew connectedDebugAndroidTest  # UI and database tests, need a running device
```

The UI tests use in-memory repositories, so they need neither a Firebase account nor a network.

## Architecture

The app follows Clean Architecture with MVVM and unidirectional data flow. The domain layer is plain Kotlin and knows nothing about Android, Firebase or Retrofit.

```mermaid
flowchart TD
    subgraph UI["ui: Jetpack Compose"]
        Screen["Route and Screen"]
    end
    subgraph Presentation["presentation"]
        VM["ViewModel<br/>StateFlow of UiState, one-shot UiEvent"]
    end
    subgraph Domain["domain: plain Kotlin"]
        UC["Use cases"]
        Repo["Repository interfaces"]
    end
    subgraph Data["data"]
        Impl["Repository implementations<br/>DTO and entity mappers"]
        Room[("Room")]
        DataStore[("DataStore")]
        Retrofit["Retrofit"]
        Firebase["Firebase"]
    end

    Screen -->|events| VM
    VM -->|state| Screen
    VM --> UC
    UC --> Repo
    Impl -.->|implements| Repo
    Impl --> Room
    Impl --> DataStore
    Impl --> Retrofit
    Impl --> Firebase
```

- **State.** A screen renders one immutable `UiState` and sends events back through functions. Messages and navigation are delivered once through a channel.
- **Offline books.** The UI observes Room. A refresh writes the API response to Room, so a failed request leaves the cached books on the screen.
- **Offline tasks.** Firestore applies writes to its local cache and sends them when the network returns.
- **Errors.** The data layer turns Firebase and network exceptions into `AppError`, and the presentation layer picks the text for it.

### Packages

```text
com.example.unitask
├── data
│   ├── analytics      Firebase Analytics
│   ├── error          exceptions to AppError
│   ├── local          Room, DataStore, location
│   ├── mapper         DTO and entity mappers
│   ├── remote         Retrofit APIs, DTOs, Firestore writes
│   └── repository     repository implementations
├── di                 Koin modules
├── domain
│   ├── analytics      AnalyticsTracker interface
│   ├── error          AppError, AppException
│   ├── location       LocationProvider interface
│   ├── model          domain models
│   ├── repository     repository interfaces
│   └── usecase        use cases
├── presentation
│   ├── state          UiState, UiEvent, error messages
│   └── viewmodel      one ViewModel per screen, session and theme
├── ui
│   ├── components     reusable composables
│   ├── navigation     routes and NavHost
│   ├── screens        screens
│   └── theme          colors, typography, spacing
├── MainActivity.kt
├── PushService.kt
└── UniTaskApplication.kt
```

## Libraries

| Library | Version |
|---|---|
| Kotlin | 2.2.10 |
| Jetpack Compose (BOM / UI) | 2026.02.01 / 1.11.0 |
| Material 3 | 1.4.0 |
| Navigation Compose | 2.8.8 |
| Lifecycle | 2.11.0 |
| Koin | 4.0.0 |
| Retrofit + Gson converter | 2.11.0 |
| Room | 2.8.5 |
| DataStore Preferences | 1.3.0 |
| Firebase BOM | 33.9.0 |
| Firebase Auth | 23.2.0 |
| Cloud Firestore | 25.1.2 |
| Firebase Cloud Messaging | 24.1.0 |
| Firebase Analytics | 22.2.0 |
| Coroutines | 1.10.1 |
| Play Services Location | 21.3.0 |

All versions are declared in [libs.versions.toml](gradle/libs.versions.toml).

## Requirements

| ID | What is done | Files |
|---|---|---|
| AR-2, AR-8, CQ-1 | Domain layer without Android, Firebase or Retrofit; separate DTOs and Room entities with mappers | [domain](app/src/main/java/com/example/unitask/domain), [data/mapper](app/src/main/java/com/example/unitask/data/mapper), [data/remote/dto](app/src/main/java/com/example/unitask/data/remote/dto) |
| AR-4 | Use cases between ViewModels and repositories, with validation in them | [domain/usecase](app/src/main/java/com/example/unitask/domain/usecase) |
| AR-5, AR-6, AR-9 | A ViewModel per screen with one read-only `StateFlow`; stateless screens that send events up | [presentation/viewmodel](app/src/main/java/com/example/unitask/presentation/viewmodel), [ui/screens](app/src/main/java/com/example/unitask/ui/screens) |
| AR-7 | Dependencies, including location, are provided by Koin; ViewModels hold no `Context` | [di](app/src/main/java/com/example/unitask/di), [LocationProvider.kt](app/src/main/java/com/example/unitask/domain/location/LocationProvider.kt), [LocationHelper.kt](app/src/main/java/com/example/unitask/data/local/LocationHelper.kt) |
| FN-2 | Create, read, update and delete for tasks | [TasksScreen.kt](app/src/main/java/com/example/unitask/ui/screens/TasksScreen.kt), [TaskDetailScreen.kt](app/src/main/java/com/example/unitask/ui/screens/TaskDetailScreen.kt), [TaskRepositoryImpl.kt](app/src/main/java/com/example/unitask/data/repository/TaskRepositoryImpl.kt) |
| FN-3 | Navigation Compose with seven destinations, a `taskId` argument and saved tab state | [AppNavigation.kt](app/src/main/java/com/example/unitask/ui/navigation/AppNavigation.kt), [Routes.kt](app/src/main/java/com/example/unitask/ui/navigation/Routes.kt) |
| FN-5, FN-11 | Loading, empty and error states with Retry; snackbars for the results of actions | [ListStateContent.kt](app/src/main/java/com/example/unitask/ui/components/ListStateContent.kt), [AppSnackbar.kt](app/src/main/java/com/example/unitask/ui/components/AppSnackbar.kt), [ErrorMapping.kt](app/src/main/java/com/example/unitask/data/error/ErrorMapping.kt) |
| FN-6, FN-8 | Room cache of books that is shown offline | [AppDatabase.kt](app/src/main/java/com/example/unitask/data/local/AppDatabase.kt), [BookDao.kt](app/src/main/java/com/example/unitask/data/local/BookDao.kt), [BookRepositoryImpl.kt](app/src/main/java/com/example/unitask/data/repository/BookRepositoryImpl.kt) |
| FN-7 | Theme and book topic are saved in DataStore | [UserPreferencesRepositoryImpl.kt](app/src/main/java/com/example/unitask/data/local/UserPreferencesRepositoryImpl.kt), [SettingsScreen.kt](app/src/main/java/com/example/unitask/ui/screens/SettingsScreen.kt) |
| FN-9 | Forms, the selected day and screen state survive rotation | [AddTaskDialog.kt](app/src/main/java/com/example/unitask/ui/components/AddTaskDialog.kt), [AddClassDialog.kt](app/src/main/java/com/example/unitask/ui/components/AddClassDialog.kt), [ScheduleScreen.kt](app/src/main/java/com/example/unitask/ui/screens/ScheduleScreen.kt) |
| FN-12 | Location permission with an explanation and a way to the app settings after a permanent refusal | [NearbyLibrariesSection.kt](app/src/main/java/com/example/unitask/ui/components/NearbyLibrariesSection.kt) |
| FN-14 | Users can access only their own documents | [firestore.rules](firestore.rules) |
| UI-2, UI-3, UI-10 | `Scaffold` with top app bars, Material 3 typography and colors, validation under fields, landscape support, animations | [ui/theme](app/src/main/java/com/example/unitask/ui/theme), [AppTopBar.kt](app/src/main/java/com/example/unitask/ui/components/AppTopBar.kt), [TitleField.kt](app/src/main/java/com/example/unitask/ui/components/TitleField.kt), [AppNavigation.kt](app/src/main/java/com/example/unitask/ui/navigation/AppNavigation.kt) |
| DD-2, DD-3, DD-4, DD-5 | Setup, libraries, architecture diagram, screenshots, video and APK links | this file |
| AR-1, AR-3, FN-1, FN-4, FN-10, FN-13, UI-1, CQ-2, DD-1, DD-6 | **TODO: fill in from the requirements document** | |

The use of AI tools is described in [AI_USAGE.md](AI_USAGE.md).
