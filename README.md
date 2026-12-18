# Visit Ledger

An Android visit log for shop rounds. Record a shop, outcome, optional note and shopfront photo even in airplane mode. Today’s list shows the newest stops first and marks each one **Pending** or **Synced**.

<img src="docs/today.png" width="300" alt="Offline visits with pending and synced status"> <img src="docs/visit.png" width="300" alt="Recording a visit in dark mode">

*Compose screens rendered in Robolectric with sample data.*

## Run

Use JDK 21 and the Android SDK with platform 37.1 and platform-tools. Set `ANDROID_HOME` or let Android Studio create `local.properties`. Connect one Android 8.0+ device or start an emulator, then run from the repository root on macOS or Linux.

```sh
./run-android
```

The script builds, installs and opens the app. The first build needs internet access for Gradle dependencies. Android Studio users can also run the **androidApp** configuration.

## Try it offline

1. Turn on airplane mode and disable Wi-Fi. Choose **Log visit**, enter a shop and select an outcome. Save.
2. Close the app and reopen it. The visit should still be marked **Pending**.
3. Restore mobile data or Wi-Fi. A red banner means offline, yellow indicates pending work and green confirms sync. Tap **Retry sync** on any pending visit to request another attempt immediately.

**Sync is a local simulation.** No account or server is needed. No data goes to the cloud. Clearing app storage or uninstalling removes the visits and private photos. Use sample data.

## How it works

- [Shared Compose UI](shared/src/commonMain/kotlin/com/saneenkp/fieldlog) contains the two screens, Material 3 themes and visit model. Inter is [bundled under the SIL Open Font License](Inter-LICENSE.txt).
- [VisitStore](androidApp/src/main/kotlin/com/saneenkp/fieldlog/VisitStore.kt) uses SQLite. The same insert that saves a visit makes it pending. The app checks for unscheduled rows on startup and resume, including visits from earlier days. The list uses local midnight boundaries.
- [Sync](androidApp/src/main/kotlin/com/saneenkp/fieldlog/Sync.kt) schedules unique work by visit ID. A missing connection, I/O failure or mismatched receipt leaves the row pending. WorkManager persists exponential backoff starting at 30 seconds. The worker checks the active route itself because some cellular networks never pass Android’s validation probe. Reconnecting while the app is running or tapping retry replaces delayed work. An acknowledged row is skipped on replay.
- Android handles the camera, storage and scheduling. The shared module declares iOS device and Apple Silicon simulator targets. There is no iOS host app.

## Verify

```sh
./gradlew :androidApp:testDebugUnitTest
./gradlew :androidApp:assembleDebug :androidApp:assembleRelease
```

Robolectric checks cover form validation, list position after saving, cellular and Wi-Fi connectivity, persistence and retries. No emulator is needed for these tests. APKs are under `androidApp/build/outputs/apk/`. The release build uses R8 and resource shrinking and is unsigned.

To compile the shared code on macOS with Xcode installed, run `./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64`.
On Linux, add `-Pkotlin.native.enableKlibsCrossCompilation=true` to the same command. This produces Kotlin libraries for both targets without linking or running an iOS app.

## What I’d change next

Replace the simulated receipt with an authenticated service that stores the visit and photo under the client-generated ID. If a response gets lost after the server commits, retrying that same ID should return the original receipt without creating a duplicate.
