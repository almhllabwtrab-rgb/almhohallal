package com.almizan.lawfirm

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.navigation.Screen
import com.almizan.lawfirm.ui.screens.backup.BackupAndSecurityScreen
import com.almizan.lawfirm.ui.screens.cases.AddEditCaseScreen
import com.almizan.lawfirm.ui.screens.cases.CaseDetailsScreen
import com.almizan.lawfirm.ui.screens.cases.CasesListScreen
import com.almizan.lawfirm.ui.screens.dashboard.DashboardScreen
import com.almizan.lawfirm.ui.screens.deadlines.DeadlinesCalculatorScreen
import com.almizan.lawfirm.ui.screens.documents.DocumentArchiveScreen
import com.almizan.lawfirm.ui.screens.finance.FinancialLedgerScreen
import com.almizan.lawfirm.ui.screens.hearings.DailyHearingsScreen
import com.almizan.lawfirm.ui.screens.inheritance.InheritanceCalculatorScreen
import com.almizan.lawfirm.ui.screens.sessions.SessionLogScreen
import com.almizan.lawfirm.ui.screens.splash.BiometricLockScreen
import com.almizan.lawfirm.ui.screens.splash.SplashScreen
import com.almizan.lawfirm.ui.theme.AlMizanTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()

            AlMizanTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen(
                            isBiometricLocked = isBiometricEnabled,
                            onNavigateNext = { requireLock ->
                                val dest = if (requireLock) Screen.Lock.route else Screen.Dashboard.route
                                navController.navigate(dest) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Lock.route) {
                        BiometricLockScreen(
                            onUnlocked = {
                                viewModel.setUnlocked(true)
                                navController.navigate(Screen.Dashboard.route) {
                                    popUpTo(Screen.Lock.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Screen.Dashboard.route) {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }

                    composable(Screen.DailyHearings.route) {
                        DailyHearingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenCaseDetails = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) },
                            onOpenSessionLog = { id -> navController.navigate(Screen.SessionLog.createRoute(id)) }
                        )
                    }

                    composable(Screen.CasesList.route) {
                        CasesListScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onAddCase = { navController.navigate(Screen.AddEditCase.createRoute(0L)) },
                            onOpenCaseDetails = { id -> navController.navigate(Screen.CaseDetails.createRoute(id)) },
                            onEditCase = { id -> navController.navigate(Screen.AddEditCase.createRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.AddEditCase.route,
                        arguments = listOf(navArgument("caseId") { type = NavType.LongType; defaultValue = 0L })
                    ) { backStackEntry ->
                        val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
                        AddEditCaseScreen(
                            caseId = caseId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Screen.CaseDetails.route,
                        arguments = listOf(navArgument("caseId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
                        CaseDetailsScreen(
                            caseId = caseId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onEditCase = { id -> navController.navigate(Screen.AddEditCase.createRoute(id)) },
                            onOpenSessionLog = { id -> navController.navigate(Screen.SessionLog.createRoute(id)) },
                            onOpenFinancialLedger = { id -> navController.navigate(Screen.FinancialLedger.createRoute(id)) },
                            onOpenDocumentArchive = { id -> navController.navigate(Screen.DocumentArchive.createRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.SessionLog.route,
                        arguments = listOf(navArgument("caseId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
                        SessionLogScreen(
                            caseId = caseId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Screen.FinancialLedger.route,
                        arguments = listOf(navArgument("caseId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
                        FinancialLedgerScreen(
                            caseId = caseId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Screen.DocumentArchive.route,
                        arguments = listOf(navArgument("caseId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val caseId = backStackEntry.arguments?.getLong("caseId") ?: 0L
                        DocumentArchiveScreen(
                            caseId = caseId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.InheritanceCalculator.route) {
                        InheritanceCalculatorScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Screen.DeadlinesCalculator.route) {
                        DeadlinesCalculatorScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Screen.BackupAndSecurity.route) {
                        BackupAndSecurityScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
