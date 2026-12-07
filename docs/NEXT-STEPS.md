# Next steps

1. **Form → review:** Create a draft UI model, a pure Kotlin validator, and navigation for the form and review. Require a fictional reference starting with `DEMO-`. Keep date of birth optional and reject future dates. Confirm before saving or discarding.
2. **Room:** Add the entity, DAO, explicit domain mapping and a writable repository. Keep Room as the source of truth and expose the list as Flow. Store a stable device-generated UUID; persist the approved draft as PENDING. Add DAO and restart tests.
3. **Simulated sync:** Implement a deterministic local fake behind a remote interface. Keep transport DTOs separate. Use the UUID as the idempotency key, bound transient retries, expose manual retry, and protect against stale responses with a revision check. A remote conflict must leave local data intact and display FAILED with an actionable message. Add WorkManager only if implementing persistent auto-retry. Add Retrofit only if introducing a real REST transport.
4. **Detail and Settings:** Replace the preview with a detail route and add last-updated, retry, app version, demo reset confirmation, privacy statement and the repository link.
5. **Evidence:** Add validator, ViewModel, repository sync and Compose enrollment journey tests; run a clean CI build. Capture screenshots and a short device demo before adding portfolio claims.

`DRAFT` = not confirmed; `PENDING` = saved locally but not sent; `SYNCED` = accepted by the simulated remote source; `FAILED` = needs attention. This starter only illustrates those states with sample data.
