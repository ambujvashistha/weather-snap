# WeatherSnap - Android Assignment

WeatherSnap is a polished Android application that allows users to search for real-time weather data, capture a photo using a custom camera interface, and save a detailed weather report with notes.

## Features

- **Live Weather Search:** Real-time city suggestions and weather data using the Open-Meteo API.
- **Custom Camera:** A fully custom CameraX implementation for capturing weather snapshots.
- **Image Compression:** Automatic image compression with original vs. compressed size reporting.
- **Persistence:** Local storage of reports using Room Database.
- **Data Protection:** Robust draft system that protects in-progress reports from device rotation or process death.
- **Modern UI:** Built entirely with Jetpack Compose following Material 3 guidelines.

## Technical Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM with Clean Architecture principles
- **Dependency Injection:** Hilt
- **Networking:** Retrofit & OkHttp
- **Database:** Room
- **Camera:** CameraX
- **Concurrency:** Kotlin Coroutines & StateFlow

## Setup & Running

1. Clone the repository.
2. Open the project in **Android Studio Hedgehog** (or newer).
3. The project uses `local.properties` for the SDK path; ensure your `sdk.dir` is correctly set.
4. Sync Gradle and run the `app` module on an emulator or physical device (API 24+).

## Implementation Highlights (Developer Challenge)

To handle the **Developer Judgment Challenge**, I implemented a `ReportDraftRepository`. 
- When a user initiates a report, a unique UUID-based draft is created in the Room database.
- Notes and captured images are automatically persisted to this draft.
- On app launch, the `WeatherSnapApp` class triggers a cleanup process to prune orphan image files and unfinished drafts, ensuring no storage leaks.
- If the app is closed or rotated during report creation, the `WeatherViewModel` detects the existing draft and offers the user a "Resume" option, ensuring zero data loss.

## Testing

- **Unit Tests:** Located in `app/src/test/`, covering ViewModel logic and Repository implementations.
- **UI Tests:** Located in `app/src/androidTest/`, covering Compose UI components.
