package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.data.local.EnrollmentDao
import com.mohamedmbg.fieldid.data.local.toDomain
import com.mohamedmbg.fieldid.data.local.toEntity
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.EnrollmentDraft
import com.mohamedmbg.fieldid.domain.toEnrollment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.time.Instant
import java.util.UUID

/** Room is the single source of truth; screens observe it through Flow. */
class RoomEnrollmentRepository(private val dao: EnrollmentDao) : EnrollmentRepository {
    override fun observeEnrollments(): Flow<List<Enrollment>> = dao.observeAll()
        .onStart { if (dao.count() == 0) dao.insertAll(demoEnrollments.map { it.toEntity() }) }
        .map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(draft: EnrollmentDraft) {
        dao.insert(draft.toEnrollment(UUID.randomUUID().toString(), Instant.now()).toEntity())
    }
}