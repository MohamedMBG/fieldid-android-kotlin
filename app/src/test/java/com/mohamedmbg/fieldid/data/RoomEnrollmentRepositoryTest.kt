package com.mohamedmbg.fieldid.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mohamedmbg.fieldid.data.local.FieldIdDatabase
import com.mohamedmbg.fieldid.data.local.toDomain
import com.mohamedmbg.fieldid.data.local.toEntity
import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.domain.toEnrollment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.mohamedmbg.fieldid.data.remote.FakeIdentityRemote
import com.mohamedmbg.fieldid.data.remote.RemoteMode
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
class RoomEnrollmentRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val draft = EnrollmentDraft("  Demo Nova ", "2000-01-31", DocumentType.PASSPORT, "DEMO-42")

    // A file database (not in-memory) so a test can close and reopen it like an app restart.
    private fun open() = Room.databaseBuilder(context, FieldIdDatabase::class.java, "test.db")
        .addMigrations(FieldIdDatabase.migration1To2).allowMainThreadQueries().build()

    private inline fun <T> withDatabase(block: (FieldIdDatabase) -> T): T {
        val db = open()
        return try {
            block(db)
        } finally {
            db.close()
        }
    }

    @After fun tearDown() { context.deleteDatabase("test.db") }

    @Test fun firstLaunchSeedsDemoRecordsOnce() = runTest {
        val db = open()
        val repository = RoomEnrollmentRepository(db.enrollmentDao(), FakeIdentityRemote(latencyMs = 0), retryDelayMs = 0)
        assertEquals(demoEnrollments.size, repository.observeEnrollments().first().size)
        assertEquals(demoEnrollments.size, repository.observeEnrollments().first().size)
        db.close()
    }

    @Test fun savedDraftIsPendingAndSurvivesRestart() = runTest {
        val first = open()
        RoomEnrollmentRepository(first.enrollmentDao(), FakeIdentityRemote(latencyMs = 0), retryDelayMs = 0).save(draft)
        first.close()

        val second = open()
        val saved = RoomEnrollmentRepository(second.enrollmentDao(), FakeIdentityRemote(latencyMs = 0), retryDelayMs = 0).observeEnrollments().first()
            .single { it.documentReference == "DEMO-42" }
        second.close()

        assertEquals("Demo Nova", saved.fullName)
        assertEquals(LocalDate.parse("2000-01-31"), saved.dateOfBirth)
        assertEquals(SyncStatus.PENDING, saved.syncStatus)
        assertTrue(saved.referenceCode.startsWith("FIELD-"))
    }

    @Test fun editingASyncedRecordRequeuesItAndPreservesItsIdentityAfterRestart() = runTest {
        val remote = FakeIdentityRemote(latencyMs = 0)
        val original = withDatabase { db ->
            val repo = RoomEnrollmentRepository(db.enrollmentDao(), remote)
            repo.save(draft)
            repo.syncPending()
            val original = repo.observeEnrollments().first().single()
            repo.save(draft.copy(fullName = "Demo Comet"), original.id)
            original
        }
        withDatabase { reopened ->
            val saved = reopened.enrollmentDao().observeAll().first().single().toDomain()
            assertEquals(original.id, saved.id)
            assertEquals(original.referenceCode, saved.referenceCode)
            assertEquals(original.createdAt, saved.createdAt)
            assertEquals(original.revision, saved.revision)
            assertEquals("Demo Comet", saved.fullName)
            assertEquals(SyncStatus.PENDING, saved.syncStatus)
        }
    }

    @Test fun migrationFromVersionOnePreservesSavedRecords() = runTest {
        context.openOrCreateDatabase("test.db", Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("""CREATE TABLE enrollments (id TEXT NOT NULL PRIMARY KEY, referenceCode TEXT NOT NULL,
                fullName TEXT NOT NULL, dateOfBirth TEXT, documentType TEXT NOT NULL, documentReference TEXT NOT NULL,
                createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, syncStatus TEXT NOT NULL,
                lastSyncError TEXT, revision INTEGER NOT NULL)""")
            db.execSQL("""INSERT INTO enrollments VALUES ('saved-id', 'FIELD-17', 'Demo Comet', NULL,
                'PASSPORT', 'DEMO-17', 0, 0, 'PENDING', NULL, 0)""")
            db.version = 1
        }
        withDatabase { db ->
            val saved = db.enrollmentDao().observeAll().first().single()
            assertEquals("saved-id", saved.id)
            assertEquals(SyncStatus.PENDING, saved.syncStatus)
            assertEquals(null, saved.conflictRevision)
        }
    }

    @Test fun entityMappingRoundTrips() {
        val record = draft.toEnrollment("id-1", Instant.parse("2026-12-08T10:15:30.123Z"))
        assertEquals(record, record.toEntity().toDomain())
    }

    @Test fun resetRestoresSamplesAndServerMode() = runTest {
        withDatabase { db ->
            val remote = FakeIdentityRemote(latencyMs = 0)
            val repo = RoomEnrollmentRepository(db.enrollmentDao(), remote)
            repo.save(draft)
            remote.mode.value = RemoteMode.OFFLINE
            repo.resetDemo()
            assertEquals(demoEnrollments, repo.observeEnrollments().first())
            assertEquals(RemoteMode.ONLINE, remote.mode.value)
        }
    }
}
