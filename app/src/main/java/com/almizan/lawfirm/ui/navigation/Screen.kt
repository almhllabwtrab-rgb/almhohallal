package com.almizan.lawfirm.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Lock : Screen("lock")
    data object Dashboard : Screen("dashboard")
    data object DailyHearings : Screen("daily_hearings")
    data object CasesList : Screen("cases_list")
    data object AddEditCase : Screen("add_edit_case?caseId={caseId}") {
        fun createRoute(caseId: Long = 0L) = "add_edit_case?caseId=$caseId"
    }
    data object CaseDetails : Screen("case_details/{caseId}") {
        fun createRoute(caseId: Long) = "case_details/$caseId"
    }
    data object SessionLog : Screen("session_log/{caseId}") {
        fun createRoute(caseId: Long) = "session_log/$caseId"
    }
    data object FinancialLedger : Screen("financial_ledger/{caseId}") {
        fun createRoute(caseId: Long) = "financial_ledger/$caseId"
    }
    data object DocumentArchive : Screen("document_archive/{caseId}") {
        fun createRoute(caseId: Long) = "document_archive/$caseId"
    }
    data object InheritanceCalculator : Screen("inheritance_calculator")
    data object DeadlinesCalculator : Screen("deadlines_calculator")
    data object BackupAndSecurity : Screen("backup_security")
}
