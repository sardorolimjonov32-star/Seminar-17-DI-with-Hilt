# Seminar 16 — Dependency Injection with Hilt

A Kotlin Android sample for the seminar on Dependency Injection (DI), Hilt, modules, bindings, qualifiers, scopes and testing.

## What's included

- `@HiltAndroidApp` application and `@AndroidEntryPoint` Activity/receiver.
- Constructor and field injection examples.
- `@Binds` for the `Logger` and repository interfaces.
- `@Provides` modules for Retrofit, two qualified OkHttp clients, Room, base URL and coroutine dispatcher.
- `@Singleton` bindings and `@ApplicationContext` usage.
- Room note storage, Retrofit GitHub service, repository and Compose UI.
- `@HiltViewModel`, `hiltViewModel()` and a `SavedStateHandle` detail ViewModel.
- Ten JVM unit tests and a basic Hilt instrumented injection test.
- Full question-by-question notes in [`NOTES.md`](NOTES.md).

## Requirements

- Android Studio with Android SDK 36 installed
- JDK 17
- Android Studio can generate a Gradle wrapper on first import if one is not present in the archive.
- Internet access for the first Gradle dependency sync

## Open and run

1. Extract the ZIP.
2. Open the `Seminar-16-DI-with-Hilt` folder in Android Studio.
3. Allow Gradle to sync and install any requested SDK components.
4. Select the `app` run configuration and launch it on an emulator/device.
5. Add a note on the first screen. Notes are stored in the local Room database.
6. Open Logcat and filter by `Seminar16` to see the injected logger output.

Run JVM tests from the project root:

```bash
./gradlew test
```

On Windows:

```powershell
.\gradlew.bat test
```

Run instrumented tests on a connected device/emulator:

```bash
./gradlew connectedAndroidTest
```

## Dependency graph

```text
MainActivity / Compose UI
        |
        v
  NotesViewModel  <--- Hilt ViewModelComponent
        |
        v
  NoteRepository (interface)
        |
        +---- @Binds ----> RoomNoteRepository
                              |
                +-------------+-------------+
                |                           |
                v                           v
             NoteDao                  GitHubService
                |                           |
                v                           v
           AppDatabase                  Retrofit
                |                           |
                v                           v
       @ApplicationContext             @ApiClient
             Context                  OkHttpClient
```

## Hilt setup

The Hilt version is `2.57.1`. The root Gradle file declares the plugin with `apply false`; the app module applies it with KSP and includes both `hilt-android` and `hilt-compiler`. Versions are managed in `gradle/libs.versions.toml`.

## Important note about the practical experiments

The project contains the main working examples and expected explanations. Some seminar questions specifically require intentionally breaking a build, running an emulator, observing lifecycle/scope behavior, or migrating the separate Lecture 21 Notes app. Those observations are not invented. See `NOTES.md` for each question and the items that still need to be verified locally.
