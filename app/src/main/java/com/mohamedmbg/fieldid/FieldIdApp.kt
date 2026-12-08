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
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.ui.enrollment.EnrollmentViewModel
import com.mohamedmbg.fieldid.ui.records.RecordsViewModel

class FieldIdApp : Application() {
    val remote = FakeIdentityRemote()

    val repository: EnrollmentRepository by lazy {
        val db = Room.databaseBuilder(this, FieldIdDatabase::class.java, "fieldid.db")
            .addMigrations(FieldIdDatabase.migration1To2)
            .build()
        RoomEnrollmentRepository(db.enrollmentDao(), remote)
    }

    companion object {
        val viewModels = viewModelFactory {
            initializer { RecordsViewModel(app().repository, app().remote) }
        }

        fun enrollmentViewModels(record: Enrollment?) = viewModelFactory {
            initializer { EnrollmentViewModel(app().repository, record) }
        }

        private fun CreationExtras.app() = this[APPLICATION_KEY] as FieldIdApp

    }
}
