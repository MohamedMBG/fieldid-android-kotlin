package com.mohamedmbg.fieldid.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "enrollments")
data class EnrollmentEntity (
    @PrimaryKey val id : String,
    val referenceCode: String,
    val fullName: String,
    val dateOfBirth: String?, // ISO yyyy-MM-dd
    val documentType: DocumentType,
    val documentReference: String,
    val createdAt: Long, // epoch millis
    val updatedAt: Long,
    val syncStatus: SyncStatus,
    val lastSyncError: String?,
    val revision: Long,
    val conflictRevision: Long?,
)

fun EnrollmentEntity.toDomain() = Enrollment(
    id = id,
    referenceCode = referenceCode,
    fullName = fullName,
    dateOfBirth = dateOfBirth?.let(LocalDate::parse),
    documentType = documentType,
    documentReference = documentReference,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt),
    syncStatus = syncStatus,
    lastSyncError = lastSyncError,
    revision = revision,
    conflictRevision = conflictRevision,
)
fun Enrollment.toEntity() = EnrollmentEntity(
    id = id,
    referenceCode = referenceCode,
    fullName = fullName,
    dateOfBirth = dateOfBirth?.toString(),
    documentType = documentType,
    documentReference = documentReference,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli(),
    syncStatus = syncStatus,
    lastSyncError = lastSyncError,
    revision = revision,
    conflictRevision = conflictRevision,
)
