package com.almizan.lawfirm.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.almizan.lawfirm.alarm.SessionAlarmScheduler
import com.almizan.lawfirm.data.local.AppDatabase
import com.almizan.lawfirm.data.local.AppSettings
import com.almizan.lawfirm.data.local.SettingsManager
import com.almizan.lawfirm.data.local.entity.*
import com.almizan.lawfirm.data.repository.LawFirmRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LawFirmViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = LawFirmRepository(db)
    private val settingsManager = SettingsManager(application)

    val settings: StateFlow<AppSettings> = settingsManager.settings

    val allCases: StateFlow<List<CaseEntity>> = repository.getAllCases()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCasesCount: StateFlow<Int> = repository.getActiveCasesCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val upcomingSessions: StateFlow<List<SessionEntity>> =
        repository.getUpcomingSessions(System.currentTimeMillis() - 86_400_000L)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalAgreedFees: StateFlow<Double> = repository.getTotalAgreedFees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCollectedFees: StateFlow<Double> = repository.getTotalCollectedFees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allDeadlines: StateFlow<List<LegalDeadlineEntity>> = repository.getAllDeadlines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow("الكل")
    val selectedCategoryFilter: StateFlow<String> = _selectedCategoryFilter.asStateFlow()

    val filteredCases: StateFlow<List<CaseEntity>> = combine(
        allCases, _searchQuery, _selectedCategoryFilter
    ) { cases, query, category ->
        cases.filter { c ->
            val matchesCategory = category == "الكل" || c.caseType == category
            val matchesQuery = query.isBlank() ||
                    c.caseNumber.contains(query, ignoreCase = true) ||
                    c.clientName.contains(query, ignoreCase = true) ||
                    c.opponentName.contains(query, ignoreCase = true) ||
                    c.courtName.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSettings(updater: (AppSettings) -> AppSettings) {
        settingsManager.updateSettings(updater)
    }

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun updateCategoryFilter(cat: String) {
        _selectedCategoryFilter.value = cat
    }

    fun getCaseById(id: Long): Flow<CaseEntity?> = repository.getCaseById(id)
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = repository.getSessionsForCase(caseId)
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = repository.getDocumentsForCase(caseId)
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePaymentEntity>> = repository.getPaymentsForCase(caseId)

    fun saveCase(caseEntity: CaseEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveCase(caseEntity)
            onSaved(id)
        }
    }

    fun deleteCase(caseEntity: CaseEntity) {
        viewModelScope.launch {
            repository.deleteCase(caseEntity)
        }
    }

    fun saveSessionWithAlarm(session: SessionEntity, caseEntity: CaseEntity) {
        viewModelScope.launch {
            val id = repository.saveSession(session)
            val savedSession = session.copy(id = if (session.id == 0L) id else session.id)
            SessionAlarmScheduler.scheduleSessionAlarm(getApplication(), savedSession, caseEntity)
        }
    }

    fun deleteSession(session: SessionEntity) {
        viewModelScope.launch {
            SessionAlarmScheduler.cancelSessionAlarm(getApplication(), session.id)
            repository.deleteSession(session)
        }
    }

    fun addDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.saveDocument(doc)
        }
    }

    fun deleteDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
        }
    }

    fun addPayment(payment: FeePaymentEntity) {
        viewModelScope.launch {
            repository.savePayment(payment)
        }
    }

    fun deletePayment(payment: FeePaymentEntity) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    fun addLegalDeadline(deadline: LegalDeadlineEntity) {
        viewModelScope.launch {
            repository.saveDeadline(deadline)
        }
    }

    fun deleteLegalDeadline(deadline: LegalDeadlineEntity) {
        viewModelScope.launch {
            repository.deleteDeadline(deadline)
        }
    }
}
