package com.mohamedmbg.fieldid

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mohamedmbg.fieldid.data.DemoEnrollmentRepository
import com.mohamedmbg.fieldid.data.EnrollmentRepository
import com.mohamedmbg.fieldid.ui.enrollment.EnrollmentViewModel
import com.mohamedmbg.fieldid.ui.records.RecordsViewModel

class FieldIdApp : Application() {
    val repository : EnrollmentRepository by lazy { DemoEnrollmentRepository() }

    companion object {
        val viewModels = viewModelFactory {
            initializer { RecordsViewModel(app().repository) }
            initializer { EnrollmentViewModel(app().repository) }
        }


        private fun CreationExtras.app() = this[APPLICATION_KEY] as FieldIdApp

    }
}