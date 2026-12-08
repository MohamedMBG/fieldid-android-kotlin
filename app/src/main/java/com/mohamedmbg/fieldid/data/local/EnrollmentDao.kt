package com.mohamedmbg.fieldid.data.local
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnrollmentDao {
    @Query("SELECT * FROM enrollments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<EnrollmentEntity>>

    // Default ABORT: an id clash fails loudly instead of overwriting a record.
    @Insert
    suspend fun insert(entity: EnrollmentEntity)

    // IGNORE: seeding twice never duplicates or overwrites.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(entities: List<EnrollmentEntity>)

    @Query("SELECT COUNT(*) FROM enrollments")
    suspend fun count(): Int
}