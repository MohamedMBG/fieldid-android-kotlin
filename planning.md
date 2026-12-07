# FieldID — Kotlin Android Project Plan

## 1. Project goal

Build a polished, native Android demo that shows practical Kotlin ability through a realistic field identity-enrollment workflow. The project should strengthen the user's IDEMIA Android PFE application by making Kotlin, Android architecture, offline behavior, API integration, and testing visible in a public GitHub repository.

**Portfolio positioning:** a software-engineering demo for fictional records. It is not a biometric product and must not contain real people's identity data, documents, face images, fingerprints, or credentials.

**Target completion:** 10–14 focused work sessions (about two weeks part-time).

## 2. Product brief

An authorized field operator can create a fictional enrollment record, review it, save it locally when offline, and synchronize it when a connection is available. The app communicates whether each record is a draft, waiting to sync, synced, or needs attention.

### Primary user flow

1. Open the record list and see locally saved demo records.
2. Start a new enrollment and enter fictional demographic fields.
3. Validate required fields and show clear inline errors.
4. Review the information and explicitly confirm saving.
5. Save the record to the local database and show its sync status.
6. Trigger synchronization, then inspect success or a recoverable failure.
7. Open a record detail screen and see its status and last-updated time.

### MVP screens

- **Record list:** search/filter by status, empty state, sync indicator, manual sync action.
- **New enrollment:** short multi-section form, validation, discard confirmation.
- **Review:** read-only confirmation before saving.
- **Record detail:** fictional record fields, local/remote status, retry action.
- **Settings/about:** app version, demo-data reset, privacy statement, architecture and GitHub link.

Keep the flow focused. No account system is needed for a portfolio demo.

## 3. Technical choices

| Area | Choice | Evidence it demonstrates |
|---|---|---|
| Language | Kotlin | Null safety, data classes, sealed types, extension functions where useful |
| UI | Jetpack Compose + Material 3 | Native Android UI implementation |
| Presentation | ViewModel + immutable `UiState` + `StateFlow` | Kotlin state handling and MVVM |
| Async | Coroutines and Flow | Suspended calls, cancellation, observable data |
| Local storage | Room | Offline persistence and database modeling |
| Networking | Retrofit + OkHttp | REST/JSON integration and error handling |
| Background work | WorkManager, only if automatic retry is implemented | Persistent sync after connectivity returns |
| Dependency injection | Hilt, or constructor injection if keeping the MVP smaller | Testable dependency boundaries |
| Tests | JUnit, coroutine test utilities, Compose UI test | Verifiable Kotlin logic and user flows |
| CI | GitHub Actions build and test workflow | Reproducible project quality checks |

Use a small layered architecture: Compose UI → ViewModel → repository → Room and remote data source. The repository owns the source-of-truth and sync decisions. Start with one app module and package by feature/layer; do not add multiple Gradle modules unless a real separation need appears.

## 4. Data and synchronization design

### Enrollment record

- `id`: UUID generated on device
- `referenceCode`: readable demo reference
- `fullName`: fictional value
- `dateOfBirth`: optional, validated date
- `documentType`: enum such as passport or national ID
- `documentReference`: clearly fictional reference, never a real document number
- `createdAt` and `updatedAt`: timestamps
- `syncStatus`: `DRAFT`, `PENDING`, `SYNCED`, or `FAILED`
- `lastSyncError`: optional safe, user-readable message
- `revision`: local version used to detect stale updates

Keep transport DTOs separate from Room entities and domain models. Do not store biometric templates or real document images.

### Sync behavior

- Saving a record succeeds locally even if the network is unavailable.
- A repository exposes Room-backed records as a Flow; the UI reflects database changes.
- Sync sends pending records through an interface such as `IdentityRemoteDataSource`.
- Retry transient failures with a bounded policy; expose a manual retry as well.
- Use a stable record UUID as an idempotency key so retrying does not create duplicates.
- Demonstrate conflict handling with a simple rule: if the remote revision differs from the local base revision, mark the item `FAILED` with a conflict message and let the operator review it. Do not silently overwrite data.
- For the demo, use a deterministic fake remote source that can simulate success, latency, offline state, and server failure. Keep the interface ready for a real REST endpoint; do not make the project depend on an unreliable public API.

## 5. Scope boundaries

### Build in the MVP

- Kotlin-first app and accessible Compose layouts
- Record creation, review, list, detail, search, and status filtering
- Room persistence and demo seed data
- Repository-backed state with ViewModel and `StateFlow`
- Simulated API sync, retry, and conflict state
- Validation and loading/empty/error/success UI states
- Unit tests for validation, repository sync, and ViewModel state transitions
- A small Compose test for creating and saving a record
- README, screenshots, architecture diagram, and a short demo recording

### Defer unless the MVP is complete

- Real backend or user authentication
- Real identity-document capture or biometric enrollment
- Encryption claims or security features that have not been independently reviewed
- Multi-user roles, cloud deployment, analytics, push notifications, elaborate animations
- Additional features that do not improve Kotlin or Android evidence

## 6. Implementation schedule

| Sessions | Deliverable | Completion check |
|---|---|---|
| 1 | Create public GitHub repo, Android project, package naming, basic Compose theme, README outline | App launches on emulator; repo has a useful description and initial commit |
| 2 | Sketch list, form, review, and detail screens; add navigation and sample data | All screens are reachable; loading/empty states have a rough design |
| 3 | Define domain model, status enum, validation rules, and repository contracts | Rules are written down and independent of UI code |
| 4–5 | Add Room entities/DAO/database and local repository implementation | Create/edit/read operations survive app restart |
| 6 | Add ViewModels, `StateFlow` UI state, form validation, and error handling | UI updates from repository state; no direct database calls from Composables |
| 7–8 | Add fake remote API and synchronization state machine | Online success, offline queue, retry, and conflict are demonstrable |
| 9 | Add unit tests for validators, repository, and ViewModel | Core behavior is covered, including failure paths |
| 10 | Add Compose UI test, accessibility labels, and responsive layout pass | Main form-to-save journey is testable and readable |
| 11 | Add CI build/test workflow and fix build issues | GitHub Actions runs successfully on a clean checkout |
| 12 | Prepare seed data, screenshots, short demo video, architecture diagram | A recruiter can understand the project without running it |
| 13–14 (buffer) | Polish copy, remove defects, review code, tag v1.0 | README claims match the code; no secrets or personal data are committed |

Keep commits small and descriptive, for example `feat: persist enrollments with Room` and `test: cover retryable sync failures`. Create issues or GitHub Projects cards for each session if tracking helps, but avoid spending a day on project-management setup.

## 7. Definition of done

- A new user can clone the repository, follow the README, and launch the app.
- The main enrollment flow works without network access.
- Sync success, retryable failure, and conflict are visible and reproducible.
- Data access is behind repositories; UI state is owned by ViewModels.
- The essential validation and sync logic has automated tests.
- The repository has no real identity data, secrets, or unsupported security claims.
- Screenshots, a brief demo, and a concise architecture explanation are available in the README.
- CV and LinkedIn descriptions state only features that are actually implemented.

## 8. GitHub presentation

Suggested repository name: `fieldid-android-kotlin`.

README sections:

1. One-sentence purpose and animated/screenshot preview
2. Features and demo credentials (if any; preferably no login)
3. Technology stack
4. Architecture diagram and sync-state explanation
5. Build/run instructions and required Android Studio/JDK versions
6. How to run unit and UI tests
7. Privacy and demo-data note
8. Known limitations and next steps

Pin the repository only after the main flow, screenshots, and README are complete. Add topics such as `android`, `kotlin`, `jetpack-compose`, `mvvm`, `room`, and `offline-first`.

## 9. CV bullet after completion

Use a bullet like this only after the listed features are implemented:

**FieldID — Kotlin, Android, Jetpack Compose, Room, Retrofit, Coroutines**  
Built an offline-first Android enrollment demo using MVVM and repository-based architecture; implemented local record persistence, retryable synchronization states, and automated tests.

If the app uses only a fake remote data source, say **simulated synchronization** rather than implying a production API integration. If Retrofit is not used in the finished version, remove it from the stack line.

## 10. First work session

1. Create the `fieldid-android-kotlin` repository.
2. Generate a Kotlin Android app with Compose and a minimum SDK compatible with your development device/emulator.
3. Add a short README explaining that it uses fictional data and simulates identity enrollment.
4. Implement only the record-list screen with static sample records and a clear sync-status badge.
5. Commit the launchable baseline before adding persistence or networking.
