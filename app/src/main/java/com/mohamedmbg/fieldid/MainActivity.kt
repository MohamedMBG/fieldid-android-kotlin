package com.mohamedmbg.fieldid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mohamedmbg.fieldid.data.DemoEnrollmentRepository
import com.mohamedmbg.fieldid.ui.records.RecordsScreen
import com.mohamedmbg.fieldid.ui.records.RecordsViewModel
import com.mohamedmbg.fieldid.ui.theme.FieldIdTheme

class MainActivity : ComponentActivity() {
    private val recordsFactory = viewModelFactory {
        initializer { RecordsViewModel(DemoEnrollmentRepository()) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldIdTheme {
                val model: RecordsViewModel = viewModel(factory = recordsFactory)
                RecordsScreen(
                    state = model.uiState.collectAsStateWithLifecycle().value,
                    onQueryChanged = model::setQuery,
                    onStatusSelected = model::setStatus,
                )
            }
        }
    }
}
