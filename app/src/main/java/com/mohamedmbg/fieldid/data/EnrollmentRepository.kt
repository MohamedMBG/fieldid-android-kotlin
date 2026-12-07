package com.mohamedmbg.fieldid.data

import com.mohamedmbg.fieldid.domain.Enrollment
import kotlinx.coroutines.flow.Flow

/** The Room implementation can later replace the demo source without changing the screen. */
interface EnrollmentRepository {
    fun observeEnrollments(): Flow<List<Enrollment>>
}
