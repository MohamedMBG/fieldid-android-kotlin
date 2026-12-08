package com.mohamedmbg.fieldid.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// shortcut: no exported schema or migrations; add both before changing the table after v1.0.
@Database(entities = [EnrollmentEntity::class], version = 1, exportSchema = false)
abstract class FieldIdDatabase : RoomDatabase() {
    abstract fun enrollmentDao(): EnrollmentDao
}