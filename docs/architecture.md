# How Visit Ledger works

[Run the app and try the offline flow](../README.md)

The design starts with one question. If Android closes the app immediately after a save, what information survives? A single SQLite row contains both the visit and its pending status. That makes the database the source of truth for what the agent recorded and what still needs to sync.

## Module boundaries

```mermaid
flowchart TD
    subgraph Shared["shared · Compose Multiplatform"]
        Form[VisitFormScreen]
        Today[TodayScreen]
        Model[Visit, Outcome, Day]
    end
    subgraph Android["androidApp · Android"]
        Activity[MainActivity]
        Host[VisitLedgerRoot]
        Repo[VisitRepository]
        VM[VisitViewModel]
        DB[(VisitStore · SQLite)]
        Network[NetworkMonitor]
        Jobs[WorkManager]
        Worker[SyncWorker]
        Camera[Camera + FileProvider]
        Files[Private photo files]
        Stub[Simulated receipt]
    end
    Activity --> Host
    Host -->|shows| Form
    Host -->|shows| Today
    Form -->|save callback| VM
    Form -->|capture callback| Camera
    Camera --> Files
    Files -->|Coil preview| Host
    VM -->|save or load| Repo
    Repo -->|insert or query| DB
    DB -->|change signal| Repo
    Repo -->|updated day| VM
    VM -->|screen state| Host
    DB -->|query result| Model
    Model --> Today
    Network -->|route changes| Repo
    Repo -->|unique work per ID| Jobs
    Jobs --> Worker
    Worker -->|check route| Network
    Worker -->|read pending row| DB
    Worker --> Stub
    Stub -->|matching ID| Worker
    Worker -->|mark synced| DB
```

The UI uses an MVVM pattern. The shared screens receive values and callbacks. The Android host supplies platform behavior. With two screens, a single editing flag is enough to choose the current screen. The application owns one lazily created database helper and one network monitor so the activity and background workers share them.

### Where to read the code

| File | Responsibility |
| --- | --- |
| [model](../shared/src/commonMain/kotlin/com/saneenkp/fieldlog/model) | Visit, Outcome, Day and VisitDraft. The draft supplies input limits and save eligibility. |
| [ui/today/TodayScreen.kt](../shared/src/commonMain/kotlin/com/saneenkp/fieldlog/ui/today/TodayScreen.kt) | List rendering and scroll identity. VisitRow, SyncBanner and EmptyDay live alongside the screen. |
| [ui/form/VisitFormScreen.kt](../shared/src/commonMain/kotlin/com/saneenkp/fieldlog/ui/form/VisitFormScreen.kt) | Draft restoration, inputs, photo controls and discard confirmation. OutcomeSelector renders the choices. |
| [ui/theme/VisitLedgerTheme.kt](../shared/src/commonMain/kotlin/com/saneenkp/fieldlog/ui/theme/VisitLedgerTheme.kt) | Material 3 colors and locally bundled Inter typography |
| [ui/components/ActionButton.kt](../shared/src/commonMain/kotlin/com/saneenkp/fieldlog/ui/components/ActionButton.kt) | Shared primary button for both screens |
| [VisitLedgerApp.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/VisitLedgerApp.kt) | Application-scoped dependencies shared by the activity and workers |
| [MainActivity.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/MainActivity.kt) | Android entry point and lifecycle-aware observation |
| [ui/VisitLedgerRoot.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/ui/VisitLedgerRoot.kt) | Selects the screen and wires actions, clock formatting, back handling and photo previews |
| [ui/VisitViewModel.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/ui/VisitViewModel.kt) | Exposes VisitUiState, controls editing and coordinates the save and discard actions |
| [photo](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/photo) | CameraLauncher opens the system camera. DraftPhoto tracks temporary files and transfers ownership on save. |
| [data/VisitRepository.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/data/VisitRepository.kt) | Creates visits, persists them before scheduling work and recovers pending rows |
| [data/VisitStore.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/data/VisitStore.kt) | SQLite schema, local-day queries, pending IDs, acknowledgements and change signals |
| [sync/NetworkMonitor.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/sync/NetworkMonitor.kt) | Default network callback and connectivity policy |
| [sync/SyncScheduler.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/sync/SyncScheduler.kt) | Unique WorkManager requests and exponential backoff |
| [SyncWorker.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/SyncWorker.kt) | WorkManager entry point. The existing class name is retained for previously scheduled jobs. |
| [sync/VisitSync.kt](../androidApp/src/main/kotlin/com/saneenkp/fieldlog/sync/VisitSync.kt) | Checks pending state and validates the receipt returned by SimulatedEndpoint |
| [Android tests](../androidApp/src/test/kotlin/com/saneenkp/fieldlog/) | Five host-side tests grouped into data, sync and UI packages |

## From entry to storage

1. **Draft.** A nonblank shop name and one outcome enable Save. The name is limited to 100 characters and the optional note to 500. Compose saves draft fields with `rememberSaveable`. Android's `SavedStateHandle` tracks editing and camera paths. Only a completed save creates a durable visit.
2. **Photo.** The system camera writes to a private file through a temporary FileProvider URI. Coil displays the file. Removing the attachment or discarding the draft deletes the selected file. A missing camera does not block saving.
3. **Commit.** The ViewModel guards against repeated taps. The repository generates a UUID and records the current epoch time in milliseconds. A coroutine performs the insert on `Dispatchers.IO`. The new row defaults to pending. If the insert fails, the form remains open and shows a storage error.
4. **Display.** After the insert, the repository schedules sync and the ViewModel closes the form. The store increments a change counter after writes. A lifecycle-aware collector reloads the day on the I/O dispatcher. The newest visit ID keys the list, so inserting a new first row resets scrolling. A status change preserves the current position.
5. **Date boundary.** The query uses the start of today up to, but excluding, the start of tomorrow in the device timezone. This handles daylight-saving changes. The screen refreshes on resume and once a minute while started. Previous records remain in storage.

### SQLite schema

The version 1 database is `visits.db`. The following fields belong to the `visits` table.

| Column | Meaning |
| --- | --- |
| `id` | Text primary key generated on the phone |
| `shop`, `outcome`, `note` | Trimmed shop and note text, plus the stored outcome enum name |
| `created` | Integer epoch milliseconds, sorted newest first with row ID as the tie-breaker |
| `photo` | Nullable private file path |
| `synced` | Integer flag, 0 pending and 1 acknowledged |

An index on `created` supports the day query. A partial index covers unsynced IDs. WorkManager stores retry scheduling separately. Schema changes require an explicit migration. Renaming an outcome also requires a plan for existing values.

## Sync and recovery

- **Scheduling.** Every save enqueues a unique job named `visit-<id>`. The worker receives only the ID. It loads the pending row from SQLite before sending. Already acknowledged rows are skipped.
- **Connectivity.** The monitor observes the default route, ignoring carrier voice networks without internet capability. It rejects captive portals and, on Android 9+, suspended routes. Wi-Fi requires Android validation. A mobile internet route can attempt a send even when carrier validation is missing. This is a scheduling signal and cannot prove a server is reachable.
- **Retry.** A missing connection, I/O error or mismatched receipt leaves the row pending. WorkManager uses exponential backoff starting at 30 seconds. Android determines the actual execution time. The worker checks connectivity itself because Android's connected-job constraint blocked a usable mobile route during device testing.
- **Reconnection.** The ViewModel starts a repository collector that scans pending IDs across all dates on startup and connectivity changes. Online, it replaces delayed jobs to request an immediate attempt. Offline, it keeps existing work. This scan also repairs the gap between a successful insert and scheduling if the process was interrupted.
- **Acknowledgement.** The stub waits 800 ms, checks connectivity again and returns the visit ID. A matching receipt flips the SQLite flag and triggers the UI refresh. A real server would need to deduplicate requests by ID, including when the server commits just before the response is lost.

The red banner indicates offline status. Yellow means work is pending. Green indicates an online empty queue or a synced record. The counter includes earlier days, so a pending visit may be outside today's visible list.

## Build and platform choices

| Area | Implementation |
| --- | --- |
| Toolchain | JDK 21, Gradle 9.5.0 wrapper, Android Gradle Plugin 9.3.3, Kotlin 2.4.21 |
| UI | Compose Multiplatform 1.13.0, Material 3, Inter, light and dark launch resources |
| Android | Minimum API 26, target 37, compile 37.1, Activity Compose 1.13.0 and Lifecycle 2.10.0 |
| Storage and jobs | Android SQLiteOpenHelper, coroutines, StateFlow and WorkManager 2.11.2 |
| Images | Activity Result TakePicture, FileProvider and Coil 3.3.0 |
| Tests | Robolectric 4.18.1, JUnit 4.13.2 and Compose UI Test 1.13.0 |
| Release | Gradle build and configuration caches, R8 optimization, resource shrinking and external signing |

The Android application ID remains `com.saneenkp.fieldlog` for upgrade continuity. The shared UI and data types compile for Android, iOS ARM64 and iOS simulator ARM64. A future iOS host would need its own lifecycle, storage, photo and scheduling integrations.

## What to improve next

### Engineering

1. Introduce an authenticated transport with idempotent writes and explicit photo upload receipts. Distinguish timeouts and rate limits from invalid requests that require user intervention.
2. Cover process termination between insert and enqueue, loss of a server receipt, schema migrations, daylight-saving boundaries and cellular handoffs with focused integration tests.
3. Bound photo size, remove unnecessary metadata and reclaim orphaned draft files. Define encryption, retention and deletion requirements before collecting real shop data.
4. Measure battery use and queue size on long offline rounds. If the queue grows, batch uploads and avoid repeatedly waking one worker per pending visit.

### Product

1. Show earlier dates and an all-days pending view. An agent should be able to find every record counted in the banner.
2. Offer recently visited shop names and follow-up reminders to reduce repeat typing and missed return visits.
3. Support corrections with a clear edit history and define how changes reach the server after a visit has synced.
