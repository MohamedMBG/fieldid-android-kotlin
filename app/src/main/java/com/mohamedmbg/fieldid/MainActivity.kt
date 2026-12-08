package com.mohamedmbg.fieldid

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.mohamedmbg.fieldid.ui.enrollment.EnrollmentFormScreen
import com.mohamedmbg.fieldid.ui.enrollment.EnrollmentViewModel
import com.mohamedmbg.fieldid.ui.enrollment.ReviewScreen
import com.mohamedmbg.fieldid.ui.records.RecordDetailScreen
import com.mohamedmbg.fieldid.ui.records.RecordsScreen
import com.mohamedmbg.fieldid.ui.records.RecordsUiState
import com.mohamedmbg.fieldid.ui.records.RecordsViewModel
import com.mohamedmbg.fieldid.ui.settings.SettingsScreen
import com.mohamedmbg.fieldid.ui.theme.FieldIdTheme

private const val ENROLLMENT_ROUTE = "enrollment?recordId={recordId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The design is light-only, so keep dark system-bar icons even in system dark mode.
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            FieldIdTheme {
                val nav = rememberNavController()
                // Activity-scoped so the list and the detail screen share one state.
                val records: RecordsViewModel = viewModel(factory = FieldIdApp.viewModels)
                val recordsState by records.uiState.collectAsStateWithLifecycle()

                NavHost(nav, startDestination = "records") {
                    composable("records") {
                        RecordsScreen(
                            state = recordsState,
                            onQueryChanged = records::setQuery,
                            onStatusSelected = records::setStatus,
                            onOpenRecord = { nav.navigate("record/$it") },
                            onNewEnrollment = { nav.navigate("enrollment") },
                            onSettings = {
                                records.clearResetResult()
                                nav.navigate("settings")
                            },
                            onSync = records::sync,
                            onDemoServerSelected = records::setDemoServer,
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            reset = records.resetState.collectAsStateWithLifecycle().value,
                            onReset = records::resetDemo,
                            onBack = nav::popBackStack,
                        )
                    }
                    composable("record/{id}") { entry ->
                        val id = entry.arguments?.getString("id")
                        val record = recordsState.all.firstOrNull { it.id == id }
                        if (record != null) {
                            RecordDetailScreen(record, onBack = nav::popBackStack,
                                onEdit = { nav.navigate("enrollment?recordId=${record.id}") },
                                onRetry = { records.retry(record.id) })
                        } else if (!recordsState.loading) {
                            // Unknown id (e.g. demo data reset): go back instead of showing a blank screen.
                            LaunchedEffect(Unit) { nav.popBackStack() }
                        }
                    }
                    // Form and review share one EnrollmentViewModel scoped to this nested graph,
                    // so a new enrollment always starts from an empty draft.
                    navigation(
                        startDestination = "form",
                        route = ENROLLMENT_ROUTE,
                        arguments = listOf(navArgument("recordId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }),
                    ) {
                        composable("form") { entry ->
                            val model = enrollmentModel(nav, entry, recordsState) ?: return@composable
                            EnrollmentFormScreen(
                                state = model.state.collectAsStateWithLifecycle().value,
                                onEdit = model::edit,
                                onReview = { if (model.requestReview()) nav.navigate("review") },
                                onDiscard = { nav.popBackStack(ENROLLMENT_ROUTE, inclusive = true) },
                            )
                        }
                        composable("review") { entry ->
                            val model = enrollmentModel(nav, entry, recordsState) ?: return@composable
                            ReviewScreen(
                                state = model.state.collectAsStateWithLifecycle().value,
                                onBack = nav::popBackStack,
                                onConfirm = model::save,
                                onSaved = { nav.popBackStack(ENROLLMENT_ROUTE, inclusive = true) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun enrollmentModel(
    nav: NavHostController,
    entry: NavBackStackEntry,
    records: RecordsUiState,
): EnrollmentViewModel? {
    val parent = remember(entry) { nav.getBackStackEntry(ENROLLMENT_ROUTE) }
    val recordId = parent.arguments?.getString("recordId")
    val record = records.all.firstOrNull { it.id == recordId }
    if (recordId != null && record == null) {
        if (!records.loading) {
            LaunchedEffect(recordId) { nav.popBackStack(ENROLLMENT_ROUTE, inclusive = true) }
        }
        return null
    }
    return viewModel(parent, factory = FieldIdApp.enrollmentViewModels(record))
}
