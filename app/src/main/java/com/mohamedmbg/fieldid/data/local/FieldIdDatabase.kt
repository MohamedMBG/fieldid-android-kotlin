package com.mohamedmbg.fieldid.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [EnrollmentEntity::class], version = 2, exportSchema = false)
abstract class FieldIdDatabase : RoomDatabase() {
    abstract fun enrollmentDao(): EnrollmentDao

    companion object {
        val migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE enrollments ADD COLUMN conflictRevision INTEGER")
            }
        }
    }
}
