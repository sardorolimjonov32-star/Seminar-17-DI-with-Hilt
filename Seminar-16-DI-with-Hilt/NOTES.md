# Seminar 16 — Notes and answers

> These notes include implementation guidance and expected outcomes. I did not claim to run Android Studio, an emulator, or deliberately broken builds in this environment. Where the assignment asks for an actual crash/build message, the exact message must be captured locally after performing that experiment.

## Section 1 — DI fundamentals and manual DI

### Q1 — HardCar vs Car
`HardCar` creates its own petrol engine, so a test cannot replace that engine with a broken or fake one without changing the class. `Car` receives an `Engine` through its constructor, so a test can pass `FakeEngine` or `BrokenEngine` and check the result without starting a real engine. The examples are in `ManualDiExamples.kt`.

### Q2 — Construct / grab / supplied
- (a) **Construct** — the class builds the Room database itself.
- (b) **Grab** — it reaches into a global `ApiInstance` to get a service.
- (c) **Supplied** — the API arrives through the constructor.
- (d) **Grab** — the composable reads the current composition's `LocalContext` value.
- (e) **Supplied** — the delegate asks the ViewModel provider/factory to supply the ViewModel.
- (f) **Supplied** — Hilt fills the field when it creates the Android entry point.

### Q3 — AppContainer
`AppContainer` is the manual place where the app creates shared objects and connects them. The project includes a small example container in `ManualDiExamples.kt`; the Android app uses Hilt modules instead. In a full Notes app, the database, DAO, HTTP client, Retrofit service and repository should normally be created once per app process, while screen state should have a shorter owner. To record the requested counts, run the app and watch Logcat; counts are not fabricated here.

### Q4 — Manual migration of the Lecture 21 Notes app
The Lecture 21 source project was not included with this assignment upload, so I could not honestly count its changed files or added lines. This project demonstrates the same constructor-injection and container approach in a clean sample. To finish the exact migration, place the earlier Notes app source beside this project and move object creation out of screens and global providers into the container/repository constructors.

### Q5 — Dependency graph and pain points
```text
NotesScreen -> NotesViewModel -> NoteRepository
NoteRepository -> NoteDao -> AppDatabase -> Application Context
NoteRepository -> GitHubService -> Retrofit -> OkHttpClient
```
The graph gets harder to manage when every screen needs its own factory, when shared objects are accidentally recreated, and when tests have no easy way to swap real services for fakes. Hilt generates much of the factory and wiring code and manages component lifetimes. It does not decide the right architecture or scope for us; those choices still belong to the developer.

## Section 2 — Setting up Hilt

### Q6 — Gradle setup and two intentional mistakes
The root `build.gradle.kts` declares the Hilt plugin with `apply false`. The app module applies the plugin and KSP, then adds `hilt-android` and `hilt-compiler` using version-catalog aliases. The Hilt version is `2.57.1`. If the compiler is missing, annotation processing does not generate the required Hilt/Dagger classes and compilation reports missing generated symbols or a Hilt processing error. If the Hilt plugin is missing while the compiler remains, the Gradle Hilt plugin integration/aggregation tasks are not configured correctly and the build fails during Hilt processing. Exact wording depends on Gradle and plugin versions; capture the actual output after temporarily making each mistake.

### Q7 — Application class
`App.kt` extends `Application` and has `@HiltAndroidApp`; the manifest registers it with `android:name=".App"`. Hilt generates a base class such as `Hilt_App` and component setup used by the application. If the manifest entry is removed, Android starts the default application class and the Hilt application component is not initialized; an entry point that needs it can fail at runtime. If the annotation is removed, generated Hilt application code is missing and Hilt setup fails during compilation. Capture the exact local crash/build output for the submission.

### Q8 — Field injection
`MainActivity` is annotated with `@AndroidEntryPoint` and receives a `Logger` field. Android creates activities, fragments and receivers itself, so we cannot normally add constructor parameters to their platform lifecycle constructors; Hilt performs field injection after creating the framework object. For classes we own, constructor injection is better because dependencies are visible, required and easy to provide in unit tests. A private injected field is not accessible to generated injection code and produces a compile-time error. Removing `@AndroidEntryPoint` means Hilt does not inject the field, so reading it can throw `UninitializedPropertyAccessException`.

### Q9 — Constructor chain and object identity
`A` needs `B`, and `B` needs `C`, so Hilt resolves the deepest dependency first: expected constructor log order is `C`, then `B`, then `A`. With no scope, each independent injection request may get a new object; Hilt does not promise the two `A` fields are identical unless the binding is scoped. The sample classes are in `ManualDiExamples.kt`. Add a scope and compare again to observe the difference.

### Q10 — Reading a Dagger error
Start at the line that says a binding/type cannot be provided; that names the missing type. Find the component or injection request that caused the graph to be built, then follow the indented dependency path to see who needs whom. A missing binding often means an interface or library class has no `@Inject` constructor and no `@Binds`/`@Provides` method; add a module binding. A dependency cycle means A needs B while B eventually needs A; break the cycle by changing responsibilities or introducing a narrower abstraction/provider where appropriate.

## Section 3 — Modules, bindings and qualifiers

### Q11 — `@Binds`
`Logger` is an interface, so Hilt cannot instantiate it directly. `LoggingModule.bindLogger` maps it to `LogcatLogger`. To use `FileLogger`, change the implementation parameter type in that single binding (assuming the implementation has an injectable constructor). Consumers still request `Logger` and do not need to know which implementation is selected.

### Q12 — `@Provides` for third-party classes
`NetworkModule` provides API and download `OkHttpClient` instances, Retrofit and `GitHubService`. These classes come from libraries, so we do not add Hilt annotations to their constructors. The providers are `@Singleton` where sharing the expensive client/service is appropriate. The Retrofit provider logs its creation; run the app and inspect Logcat to confirm it is not recreated on every screen.

### Q13 — Application context
`DatabaseModule` uses `@ApplicationContext` to tell Hilt that the database needs the application-wide context. A plain `Context` is ambiguous because Android has different context lifetimes, especially application and activity contexts. Using an activity context for a singleton database could keep an activity alive longer than intended.

### Q14 — Qualifiers
The project defines `@ApiClient` and `@DownloadClient` so two `OkHttpClient` values can coexist: the API client has a 10-second call timeout and the download client has 60 seconds. `@Named("api")` and `@Named("download")` can do the same job, but custom qualifiers are safer because they are refactor-friendly symbols and their names are checked by the compiler rather than being arbitrary strings. Dropping a qualifier leaves Hilt with an ambiguous/missing binding; reproduce and save the exact build message locally.

### Q15 — Injecting configuration and dispatchers
`@BaseUrl` identifies the URL string and `@IoDispatcher` identifies the coroutine dispatcher. The repository receives its dispatcher through the constructor and uses `withContext(io)` for database/network work. The unit tests pass `StandardTestDispatcher`, so scheduling is controlled by the test rather than a real IO thread.

## Section 4 — Components and scopes

### Q16 — Scope prediction table
| Binding | Activity 1 | Activity 2 | ViewModel | After rotation |
|---|---|---|---|---|
| No scope | New request/new instance | New instance | New instance | Recreated with owner |
| `@Singleton` | Same app instance | Same app instance | Same app instance | Same app instance |
| `@ActivityRetainedScoped` | One per retained activity | Different activity gets another | Shared within that retained activity's graph | Survives configuration change |
| `@ViewModelScoped` | Not directly owned by activity | Not shared across unrelated ViewModels | One per ViewModel component | Survives while that ViewModel survives |

The exact experiment needs two activities and a ViewModel with counters. This sample does not pretend to have executed that UI experiment; the table records the expected component behavior.

### Q17 — Component hierarchy and legality
```text
SingletonComponent
  └── ActivityRetainedComponent
       └── ActivityComponent
            ├── FragmentComponent
            └── ViewModelComponent (separate child of ActivityRetainedComponent)
```
A singleton needing an activity-scoped object is **illegal** because the longer-lived singleton could retain a shorter-lived activity object. An activity-scoped object needing a singleton is **legal** because the child can use bindings from its parent. A ViewModel-scoped object is not injected directly into an Activity; it belongs to a ViewModel component. ViewModel and activity-retained objects can survive configuration changes; activity-scoped objects are recreated with the activity, and fragment-scoped objects follow the fragment lifecycle.

### Q18 — Scope mismatch errors
A singleton depending on an activity-scoped object can keep the activity alive after it should be destroyed, causing a leak. A singleton depending on `@ActivityContext` has the same lifetime problem because an activity context belongs to one activity instance, not the whole app process.

### Q19 — Multi-module setup
A real split would put the app/application class in `:app`, database code in `:data`, and screens/ViewModels in `:feature-notes`; `:app` must depend on modules whose Hilt bindings it needs so Hilt can aggregate their metadata. This deliverable is a single-module sample because the earlier Lecture 21 Notes source was not uploaded. Removing a required module dependency means its classes/bindings are no longer on the app's compile/aggregation classpath, so imports or generated binding resolution fail.

### Q20 — Choosing scopes
- `UserSession`: usually `@Singleton` if it represents one session for the app process and is safely reset/replaced at login/logout.
- `NoteListState`: no global scope; use a ViewModel or screen owner so separate visits do not accidentally share stale UI state.
- `HttpClient`: usually `@Singleton` because it is expensive and designed to be shared; configure it immutably.
- `DateFormatter`: no scope is fine if cheap and stateless; scope only if construction is expensive and it is thread-safe.
- `AuthToken`: avoid treating it as an immutable process-wide singleton value; inject a token provider/session store that can update when the user logs in or out.

`@Singleton` is wrong for user-specific mutable state that must be cleared, screen-only state, or objects that capture an Activity. Scope is a lifetime decision, not a shortcut to avoid thinking about ownership and thread safety.

## Section 5 — Hilt in Android

### Q21 — Hilt migration
The sample demonstrates `@HiltAndroidApp`, network/database modules, a `@Binds` repository, `@HiltViewModel` and `hiltViewModel()` in Compose. The original Lecture 21 Notes project was not attached, so its `AppContainer`, factories and global providers could not be removed and its branch line counts cannot be reported. Use this project as the reference migration structure and record the actual counts from your own two branches.

### Q22 — SavedStateHandle
`NoteDetailViewModel` receives `SavedStateHandle` and reads `noteId`; navigation passes the route argument as a `Long`. The JVM test constructs it with `SavedStateHandle(mapOf("noteId" to 7L))`, showing that the argument can be tested without launching an Activity. Android's saved-state mechanism restores route arguments when the owner is recreated.

### Q23 — Real and fake repositories
`NoteRepository` is the abstraction. `RoomNoteRepository` is the real implementation and `FakeNoteRepository` provides predictable sample data for tests/demos. `RepositoryModule` binds the real implementation. To switch the app to the fake, replace that binding in a debug/test-specific module or use a build variant; do not put a runtime `if` deep inside every consumer.

### Q24 — BroadcastReceiver
`ConnectivityReceiver` is marked `@AndroidEntryPoint`, injects `Logger`, calls `super.onReceive` first and then logs the action. The receiver is created by Android, not by our code, so Hilt integrates with the framework lifecycle and performs injection as the receiver is being dispatched. Removing the `super` call can prevent Hilt's generated base receiver from performing its setup, leaving injected fields unavailable; reproduce on a device and capture the exact behavior.

### Q25 — Shared navigation-graph ViewModel
For two edit destinations to share a draft, obtain the graph's back-stack entry and pass it as the ViewModel owner: `hiltViewModel(navController.getBackStackEntry("edit"))`. Both screens then receive the same graph-owned `DraftViewModel`. When the graph is popped, its owner is cleared and the ViewModel receives `onCleared()`. The current app contains a basic notes route; the nested edit flow is an extension exercise.

## Section 6 — Testing and capstone

### Q26 — Hilt test setup
`@TestInstallIn` replaces a production module for the test source set, so tests can use a fake service/database. `@HiltAndroidTest` marks an instrumented test whose objects come from Hilt. `HiltAndroidRule` builds and controls the test component, and `hiltRule.inject()` requests field injection. A custom AndroidJUnitRunner starts `HiltTestApplication` instead of the normal application; this project includes the runner and a basic injection test. A plain JVM unit test that directly constructs a class with constructor arguments does not need Android, Hilt, a runner or an emulator.

### Q27 — Plain JVM tests
`RepositoryAndViewModelTest.kt` contains ten JVM tests using fake DAO/service/repository objects and direct constructors. They cover repository calls, note mapping, fake data and `SavedStateHandle`. Run them with `./gradlew test`; execution time depends on the machine and dependency cache, so the under-ten-second target must be checked locally.

### Q28 — Instrumented Hilt test
The project includes `hilt-android-testing`, KSP test compilation, `HiltTestRunner`, the manifest runner registration, `@HiltAndroidTest`, `HiltAndroidRule` and an injected `Logger`. Remove the runner, rule or `hiltRule.inject()` one at a time to observe the corresponding failure, then restore it. Exact error output is machine/build-version dependent and should be pasted into these notes after running on an emulator/device.

### Q29 — In-memory Room UI test
A proper version uses a test module annotated with `@TestInstallIn(replaces = [DatabaseModule::class])` to provide `Room.inMemoryDatabaseBuilder(...)`, then a Compose test adds a note and checks `onNodeWithText`. The production database module is implemented here, but the in-memory replacement/UI test still needs to be added and run in Android Studio. Running it twice should create a fresh in-memory database each time, so the second test starts empty.

### Q30 — Capstone status
Included: Hilt application setup, network/database/dispatcher/repository modules, qualifiers, Room cache, GitHub Retrofit service, Hilt ViewModel, SavedStateHandle example, Compose notes screen, a Hilt instrumented injection test, and ten JVM tests. Remaining local validation: run Gradle sync/build and tests, add MockWebServer replacement and in-memory database replacement instrumented tests, complete the edit navigation flow, capture screenshots, and confirm the emulator UI. Those are clearly listed rather than reported as completed without execution.
