package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.data.local.EnrollmentDao
import com.mohamedmbg.fieldid.data.local.EnrollmentEntity
import com.mohamedmbg.fieldid.data.local.toDomain
import com.mohamedmbg.fieldid.data.local.toEntity
import com.mohamedmbg.fieldid.data.remote.EnrollmentDto
import com.mohamedmbg.fieldid.data.remote.IdentityRemoteDataSource
import com.mohamedmbg.fieldid.data.remote.PushResult
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.domain.toEnrollment
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.util.UUID

/** Room is the single source of truth; screens observe it through Flow. */
class RoomEnrollmentRepository(
    private val dao: EnrollmentDao,
    private val remote: IdentityRemoteDataSource,
    private val retryDelayMs: Long = 500,
) : EnrollmentRepository {
    private val syncLock = Mutex() // one sync run at a time, even on double tap
    private val demoRows = demoEnrollments.map { it.toEntity() }

    override fun observeEnrollments(): Flow<List<Enrollment>> = dao.observeAll()
        .onStart { dao.seedIfEmpty(demoRows) }
        .map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(draft: EnrollmentDraft, recordId: String?) {
        if (recordId == null) {
            dao.insert(draft.toEnrollment(UUID.randomUUID().toString(), Instant.now()).toEntity())
            return
        }
        syncLock.withLock {
            val existing = checkNotNull(dao.find(recordId))
            val edited = draft.toEnrollment(recordId, Instant.now()).toEntity()
            val hasConflict = existing.conflictRevision != null
            dao.update(existing.copy(
                fullName = edited.fullName,
                dateOfBirth = edited.dateOfBirth,
                documentType = edited.documentType,
                documentReference = edited.documentReference,
                updatedAt = edited.updatedAt,
                syncStatus = if (hasConflict) SyncStatus.FAILED else SyncStatus.PENDING,
                lastSyncError = existing.lastSyncError.takeIf { hasConflict },
            ))
        }
    }

    override suspend fun syncPending() = syncLock.withLock {
        dao.pending().forEach { push(it) }
    }

    override suspend fun retry(id: String) {
        syncLock.withLock {
            dao.requeue(id, now())
            dao.find(id)?.takeIf { it.syncStatus == SyncStatus.PENDING }?.let { push(it) }
        }
    }

    override suspend fun resetDemo() = syncLock.withLock {
        dao.replaceWithDemo(demoRows)
        remote.resetDemo()
    }

    private suspend fun push(row: EnrollmentEntity) {
        val dto = row.toDto()
        var reason = ""
        repeat(MAX_ATTEMPTS) { attempt ->
            when (val result = remote.push(dto)) {
                is PushResult.Accepted ->
                    return dao.markSynced(row.id, row.revision, result.revision, now())
                is PushResult.Conflict ->
                    return dao.markFailed(row.id, row.revision, CONFLICT_MESSAGE, result.remoteRevision, now())
                is PushResult.Unavailable -> {
                    reason = result.reason
                    if (attempt < MAX_ATTEMPTS - 1) delay(retryDelayMs shl attempt) // 1x, 2x backoff
                }
            }
        }
        dao.markFailed(row.id, row.revision, "$reason. The record is still saved on this device.", null, now())
    }

    private fun now() = Instant.now().toEpochMilli()

    private fun EnrollmentEntity.toDto() = EnrollmentDto(
        id = id, baseRevision = revision, referenceCode = referenceCode, fullName = fullName,
        dateOfBirth = dateOfBirth, documentType = documentType.name, documentReference = documentReference,
    )

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val CONFLICT_MESSAGE =
            "Conflict: the demo server has a newer version of this record. Nothing was overwritten."
    }
}
