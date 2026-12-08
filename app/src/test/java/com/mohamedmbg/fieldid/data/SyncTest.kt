package com.mohamedmbg.fieldid.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.mohamedmbg.fieldid.data.local.FieldIdDatabase
import com.mohamedmbg.fieldid.data.remote.*
import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SyncTest {
    private lateinit var db: FieldIdDatabase
    private val server = FakeIdentityRemote(latencyMs = 0)
    private val draft = EnrollmentDraft("Demo Nova", "", DocumentType.PASSPORT, "DEMO-42")

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(),
            FieldIdDatabase::class.java).allowMainThreadQueries().build()
    }
    @After fun tearDown() = db.close()

    private fun repository(remote: IdentityRemoteDataSource = server) =
        RoomEnrollmentRepository(db.enrollmentDao(), remote, retryDelayMs = 0)

    private suspend fun RoomEnrollmentRepository.nova() =
        observeEnrollments().first().single { it.documentReference == "DEMO-42" }

    @Test fun onlineSyncMarksRecordSynced() = runTest {
        val repo = repository()
        repo.save(draft)
        repo.syncPending()
        assertEquals(SyncStatus.SYNCED, repo.nova().syncStatus)
        assertEquals(1L, repo.nova().revision)
    }

    @Test fun offlineRetriesThreeTimesThenFailsButKeepsRecord() = runTest {
        var calls = 0
        val repo = repository(object : IdentityRemoteDataSource {
            override suspend fun push(record: EnrollmentDto) = PushResult.Unavailable("No connection").also { calls++ }
        })
        repo.save(draft)
        repo.syncPending()
        assertEquals(3, calls)
        assertEquals(SyncStatus.FAILED, repo.nova().syncStatus)
        assertNull(repo.nova().conflictRevision)
    }

    @Test fun transientFailureRecoversWithinOneRun() = runTest {
        var calls = 0
        val repo = repository(object : IdentityRemoteDataSource {
            override suspend fun push(record: EnrollmentDto) =
                if (calls++ == 0) PushResult.Unavailable("Demo server error") else server.push(record)
        })
        repo.save(draft)
        repo.syncPending()
        assertEquals(SyncStatus.SYNCED, repo.nova().syncStatus)
    }

    @Test fun conflictKeepsLocalDataUntilOperatorChooses() = runTest {
        val repo = repository()
        repo.save(draft)
        server.mode.value = RemoteMode.CONFLICT
        repo.syncPending()
        val failed = repo.nova()
        assertEquals(SyncStatus.FAILED, failed.syncStatus)
        assertNotNull(failed.conflictRevision)
        assertEquals("Demo Nova", failed.fullName)
        server.mode.value = RemoteMode.ONLINE
        repo.save(draft.copy(fullName = "Demo Comet"), failed.id)
        repo.syncPending()
        assertEquals(SyncStatus.FAILED, repo.nova().syncStatus)
        assertEquals(failed.conflictRevision, repo.nova().conflictRevision)
        repo.retry(failed.id) // "Keep this device's version"
        assertEquals(SyncStatus.SYNCED, repo.nova().syncStatus)
        assertEquals("Demo Comet", repo.nova().fullName)
    }

    @Test fun staleResponseDoesNotOverwrite() = runTest {
        val repo = repository()
        repo.save(draft)
        val id = repo.nova().id
        db.enrollmentDao().markSynced(id, baseRevision = 99, newRevision = 100, now = 0)
        assertEquals(SyncStatus.PENDING, repo.nova().syncStatus)
    }
}
