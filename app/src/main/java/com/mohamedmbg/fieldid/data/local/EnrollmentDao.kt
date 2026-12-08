package com.mohamedmbg.fieldid.data.local
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EnrollmentDao {
    @Query("SELECT * FROM enrollments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<EnrollmentEntity>>

    // Default ABORT: an id clash fails loudly instead of overwriting a record.
    @Insert
    suspend fun insert(entity: EnrollmentEntity)

    @Query("SELECT * FROM enrollments WHERE id = :id")
    suspend fun find(id: String): EnrollmentEntity?

    @Update
    suspend fun update(entity: EnrollmentEntity)

    // IGNORE: seeding twice never duplicates or overwrites.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<EnrollmentEntity>)

    @Query("SELECT COUNT(*) FROM enrollments")
    suspend fun count(): Int

    @Transaction
    suspend fun seedIfEmpty(entities: List<EnrollmentEntity>) {
        if (count() == 0) insertAll(entities)
    }

    @Query("DELETE FROM enrollments")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceWithDemo(entities: List<EnrollmentEntity>) {
        deleteAll()
        insertAll(entities)
    }

    @Query("SELECT * FROM enrollments WHERE syncStatus = 'PENDING' ORDER BY createdAt")
    suspend fun pending(): List<EnrollmentEntity>

    // Both "mark" updates match the base revision: a stale or duplicate response changes nothing.
    @Query("""UPDATE enrollments SET syncStatus = 'SYNCED', revision = :newRevision, lastSyncError = NULL,
        conflictRevision = NULL, updatedAt = :now
        WHERE id = :id AND revision = :baseRevision AND syncStatus = 'PENDING'""")
    suspend fun markSynced(id: String, baseRevision: Long, newRevision: Long, now: Long)

    @Query("""UPDATE enrollments SET syncStatus = 'FAILED', lastSyncError = :message,
        conflictRevision = :conflictRevision, updatedAt = :now
        WHERE id = :id AND revision = :baseRevision AND syncStatus = 'PENDING'""")
    suspend fun markFailed(id: String, baseRevision: Long, message: String, conflictRevision: Long?, now: Long)

    // Operator retry. For a conflict this rebases on the server revision, which means
    // "keep this device's version". It runs only when the operator chooses it.
    @Query("""UPDATE enrollments SET syncStatus = 'PENDING', revision = COALESCE(conflictRevision, revision),
        conflictRevision = NULL, lastSyncError = NULL, updatedAt = :now
        WHERE id = :id AND syncStatus = 'FAILED'""")
    suspend fun requeue(id: String, now: Long)
}
