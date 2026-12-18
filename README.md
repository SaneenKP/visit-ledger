# Visit Ledger

A two-screen Android app for field agents who visit shops with unreliable coverage. Save a visit in airplane mode, close the app and pick up where you left off. Sync retries automatically.

## Install the Android demo

**[Download Visit Ledger 1.0.0 for Android](https://github.com/SaneenKP/visit-ledger/releases/download/v1.0.0/Visit-Ledger-1.0.0.apk)** · 1.9 MB · Android 8.0 or newer · [Release notes and checksum](https://github.com/SaneenKP/visit-ledger/releases/tag/v1.0.0)

Open the download on your Android phone and tap **Install**. If Android asks, allow installation from the browser or file manager you used. You can turn that permission off again after installation. No account or Android Studio is required.

> Already using a debug build? The demo has a different signing key. To keep your existing visits, try the demo on another device or emulator. Uninstalling the debug build deletes its local data.

## Screenshots

| Today’s visits | Log a visit |
| :---: | :---: |
| [![Today's synced visits](docs/screenshots/visits.jpg)](docs/screenshots/visits.jpg) | [![Recording a shop visit with a photo](docs/screenshots/newlog.jpg)](docs/screenshots/newlog.jpg) |
| **Offline with saved visits** | **New visit awaiting sync** |
| [![Offline banner above saved visits](docs/screenshots/offline.jpg)](docs/screenshots/offline.jpg) | [![Pending visit recorded offline](docs/screenshots/offline_pending.jpg)](docs/screenshots/offline_pending.jpg) |

These screenshots were captured on an Android phone. The last image shows an earlier build with a **Retry sync** button. Version 1.0.0 retries automatically.

[Light theme preview](docs/today.png) · [Dark theme form preview](docs/visit.png) · Rendered with sample data in Robolectric.

## Build from source

Use JDK 21, Android SDK Platform 37.1 and Android SDK Platform-Tools. Set `ANDROID_HOME` or open the project in Android Studio to create `local.properties`. Connect one authorized USB device with debugging enabled or start one emulator running Android 8.0 or later. The first build needs internet access to download dependencies.

Run this from the repository root on Linux or macOS.

```sh
./run-android
```

This builds, installs and opens the debug app. On Windows, select **androidApp** in Android Studio and click **Run**. The Gradle wrapper is included.

## Try the offline flow

1. Disable Wi-Fi and mobile data. A red banner indicates that the phone is offline.
2. Tap **Log visit**. Enter a shop name and choose **Order placed**, **Follow-up needed**, **No order** or **Shop closed**. A note and shopfront photo are optional.
3. Save. The newest visit appears at the top with a yellow **Pending** label. Close and reopen the app to check that it survived.
4. Restore mobile data or Wi-Fi. Pending work resumes automatically. Look for a green **Synced** label and a green banner when the queue is empty.

**Sync is simulated.** The local endpoint returns the visit ID after a short delay. No server receives a visit or photo. Clearing app storage or uninstalling removes the local records, including those marked synced. Use sample data.

## Implementation

The [shared module](shared/src/commonMain/kotlin/com/saneenkp/fieldlog) contains the Compose Multiplatform screens, Material 3 themes, visit model and bundled [Inter font](Inter-LICENSE.txt). The [Android app](androidApp/src/main/kotlin/com/saneenkp/fieldlog) provides lifecycle handling, SQLite storage, camera integration, connectivity and WorkManager jobs.

SQLite is the source of truth. Each new row starts pending, so the app can recover a visit even if it closes between the database commit and scheduling work. The list shows the current local day. The queue covers every day.

Start with [VisitLedgerRoot](androidApp/src/main/kotlin/com/saneenkp/fieldlog/ui/VisitLedgerRoot.kt) for screen wiring, [VisitViewModel](androidApp/src/main/kotlin/com/saneenkp/fieldlog/ui/VisitViewModel.kt) for state, or [VisitRepository](androidApp/src/main/kotlin/com/saneenkp/fieldlog/data/VisitRepository.kt) for the save and recovery paths.

See the [architecture walkthrough](docs/architecture.md) for the data flow, class map, retry policy, trade-offs and roadmap.

## Build and test

```sh
./gradlew :androidApp:testDebugUnitTest
./gradlew :androidApp:assembleDebug :androidApp:assembleRelease
```

The [five tests](androidApp/src/test/kotlin/com/saneenkp/fieldlog) run without an emulator. They cover form validation and draft restoration, list position, database reopening and day filtering, network eligibility, and failed sends followed by acknowledgement and replay.

| Output | Location |
| --- | --- |
| Installable debug APK | `androidApp/build/outputs/apk/debug/androidApp-debug.apk` |
| Unsigned release APK with R8 and resource shrinking | `androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk` |
| Test report | `androidApp/build/reports/tests/testDebugUnitTest/index.html` |

### Shared iOS compilation

Only Android has a runnable application. The following command compiles the shared Kotlin libraries for iOS devices and Apple Silicon simulators. It also works from Linux.

```sh
./gradlew -Pkotlin.native.enableKlibsCrossCompilation=true :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64
```

## What I’d change next

I’d replace the local receipt with an authenticated API using the client-generated visit ID as an idempotency key. If a response is lost after the server saves a visit, the next attempt should return the same receipt. I’d also expose older pending visits so an agent can reconcile yesterday’s work.
