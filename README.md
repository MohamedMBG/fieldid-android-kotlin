# FieldID

FieldID is an offline-first Android demo for creating, reviewing, and syncing fictional field enrollments.

[![Android checks](https://github.com/MohamedMBG/fieldid-android-kotlin/actions/workflows/android.yml/badge.svg?branch=main)](https://github.com/MohamedMBG/fieldid-android-kotlin/actions/workflows/android.yml)

[Watch the emulator walkthrough (MP4)](docs/images/fieldid-demo.mp4?raw=1)

| Records | Enrollment form | Review |
| --- | --- | --- |
| <img src="docs/images/records.png" width="240" alt="Records screen with the simulated server and sync queue"> | <img src="docs/images/enrollment.png" width="240" alt="New enrollment form filled with fictional details"> | <img src="docs/images/review.png" width="240" alt="Review screen with the details and Save to device button"> |

| Conflict detail | Settings |
| --- | --- |
| <img src="docs/images/conflict.png" width="240" alt="A record detail screen explaining a sync conflict"> | <img src="docs/images/settings.png" width="240" alt="Settings with version, privacy, architecture, and demo data reset"> |

## Try the demo

1. Open **Enrollment** and enter **Demo Juniper**, select **Passport**, and enter **DEMO-JUNIPER-01**. Date of birth is optional. Review the details and select **Save to device**.
2. Open the saved record to see **Waiting**. Records can be searched by name or reference and filtered by status. Use **Edit record** to update an existing record through the same review flow.
3. On Records, select **Offline** or **Server error** and tap **Sync now**. After three attempts, the record appears under **Issues**. Select **Online**, open the record, and tap **Retry sync** to see it become **Synced**.
4. To reproduce a conflict, use **Settings → Reset demo data** to restore the sample records. Select **Conflict** on Records, then **Sync now**. Open **Demo Cedar** to see the conflict and its retained local fields. Switch back to **Online**, reopen the record, and tap **Keep this device’s version** if you want to send those fields again.

The demo starts with four sample records. **Reset demo data** replaces all local enrollments with those samples. The app opens straight to Records.

## Architecture

Kotlin, Coroutines and StateFlow, Jetpack Compose with Material 3, Navigation Compose, and Room. Dependencies are passed through constructors.

~~~mermaid
flowchart LR
    UI[Compose screens] --> VM[ViewModels]
    VM --> Repo[EnrollmentRepository]
    Repo <--> DB[(Room)]
    Repo --> Remote[IdentityRemoteDataSource]
    Remote --> Fake[In-process simulator]
~~~

Room is the source of truth. ViewModels expose immutable UI state and observe Room through the repository. The sync code maps Room rows to separate transport models. It uses the local UUID to identify each record and the last acknowledged server revision to detect conflicts. Editing preserves the record's UUID and creation time.

| App label | Meaning |
| --- | --- |
| Draft | A local sample draft that is outside the sync queue. Reviewing and saving it queues it. |
| Waiting | Saved or edited locally and eligible for manual sync. |
| Synced | The simulator acknowledged the latest version. |
| Needs attention | The retries were exhausted or the simulator reported a conflict. The local record remains available. |

## Build and run

Install Android Studio Meerkat (2024.3.1) or newer with support for Android Gradle Plugin 8.9, JDK 17, Android SDK Platform 35, and Build Tools 35.0.0. Use a device or emulator running API 26 or higher.

~~~text
git clone https://github.com/MohamedMBG/fieldid-android-kotlin.git
~~~

Open the cloned directory in Android Studio, select JDK 17 for Gradle, and run the **app** configuration. The first build downloads Gradle and dependencies.

## Test

From the project root on Windows:

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
.\gradlew.bat :app:connectedDebugAndroidTest
~~~

Use `./gradlew` on macOS or Linux. The second command needs a connected emulator or device. GitHub Actions runs the unit suite and lint and builds both APKs. The Compose test exercises the form, review, local save, and detail screens.

## Privacy and limitations

Use fictional data only. FieldID stores enrollments in Room on the device and runs the simulated server inside the app process. Its server state resets when the process exits. Sync is initiated from the app. The demo uses no account, HTTP backend, document capture, or biometrics.

See the [project plan](planning.md) and the [portfolio description](docs/PORTFOLIO.md).
