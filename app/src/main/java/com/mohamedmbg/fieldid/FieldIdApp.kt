package com.mohamedmbg.fieldid

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.data.RoomEnrollmentRepository
import com.mohamedmbg.fieldid.data.local.FieldIdDatabase
import com.mohamedmbg.fieldid.data.remote.FakeIdentityRemote
import com.mohamedmbg.fieldid.ui.enrollment.EnrollmentViewModel
import com.mohamedmbg.fieldid.ui.records.RecordsViewModel

class FieldIdApp : Application() {
    val remote = FakeIdentityRemote()

    val repository: EnrollmentRepository by lazy {
        val db = Room.databaseBuilder(this, FieldIdDatabase::class.java, "fieldid.db")
            // shortcut: wipes and reseeds demo data on schema change; write real migrations before v1.0.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
        RoomEnrollmentRepository(db.enrollmentDao(), remote)
    }

    companion object {
        val viewModels = viewModelFactory {
            initializer { RecordsViewModel(app().repository, app().remote) }
            initializer { EnrollmentViewModel(app().repository) }
        }


        private fun CreationExtras.app() = this[APPLICATION_KEY] as FieldIdApp

    }
}