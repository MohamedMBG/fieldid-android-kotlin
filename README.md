# FieldID

A native Android portfolio starter for reviewing **fictional** field enrollment records. No login, real identity data, document scans, biometrics, or network traffic.

![FieldID Android UI design showing the record list, enrollment form, review screen, record details, and settings](docs/images/fieldid-cover.png)

*Design preview of the planned enrollment and synchronization workflow.*

## Run on Windows

1. Extract the ZIP and open the `fieldid-android-kotlin` folder in Android Studio (Meerkat 2024.3.1 or a newer release that supports AGP 8.9).
2. In SDK Manager install Android SDK Platform 35 and Build Tools 35.0.0. Set Gradle JDK to **17** in Android Studio. The starter targets API 35 and runs on Android 8.0 (API 26) or newer.
3. Let Gradle sync. The first build needs internet access for Gradle and dependencies. Start an emulator and run the **app** configuration.

From PowerShell in the project root, with JDK 17 and the Android SDK configured:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

On macOS or Linux use `./gradlew` instead. Android Studio creates `local.properties` with the machine-specific SDK path; do not commit it.

## Included

- Single `app` module: Kotlin, Jetpack Compose, Material 3, ViewModel and StateFlow.
- Record list, search, status filtering, empty state, and a read-only record preview.
- In-memory seed records and a read-only repository contract. Status chips show **sample** states, not a real sync.
- JUnit filter tests, a Gradle wrapper, and a GitHub Actions workflow. The workflow will run after you put the project in a repository.
- No Room, API, or enrollment forms yet. Nothing is persisted, sent, or uploaded by this starter.

## Where to continue

```text
Compose RecordsScreen → RecordsViewModel → EnrollmentRepository
                                               └── DemoEnrollmentRepository (bundled records)
```

See [the implementation plan](docs/NEXT-STEPS.md) for the next commit and the persistence and sync design. The app should always use fictional inputs; do not add photos or real document references.
