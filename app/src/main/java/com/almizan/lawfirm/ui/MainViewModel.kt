package com.almizan.lawfirm.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.almizan.lawfirm.AlMizanApplication
import com.almizan.lawfirm.data.local.entity.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as AlMizanApplication).repository
    private val prefs = application.getSharedPreferences("almizan_prefs", Context.MODE_PRIVATE)

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_lock", false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _isUnlocked = MutableStateFlow(!prefs.getBoolean("biometric_lock", false))
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun toggleBiometricLock(enabled: Boolean) {
        _isBiometricEnabled.value = enabled
        prefs.edit().putBoolean("biometric_lock", enabled).apply()
        if (!enabled) _isUnlocked.value = true
    }

    fun setUnlocked(unlocked: Boolean) {
        _isUnlocked.value = unlocked
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCaseTypeFilter = MutableStateFlow("الكل")
    val selectedCaseTypeFilter: StateFlow<String> = _selectedCaseTypeFilter.asStateFlow()

    fun updateSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun updateCaseTypeFilter(type: String) {
        _selectedCaseTypeFilter.value = type
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredCases: StateFlow<List<CaseEntity>> = combine(
        _searchQuery,
        _selectedCaseTypeFilter
    ) { query, type -> Pair(query, type) }
        .flatMapLatest { (query, type) ->
            val source = if (query.isBlank()) repository.getAllCases() else repository.searchCases(query)
            source.map { list ->
                if (type == "الكل") list else list.filter { it.caseType == type }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCasesCount: StateFlow<Int> = repository.getTotalCasesCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeCasesCount: StateFlow<Int> = repository.getActiveCasesCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalAgreedFees: StateFlow<Double> = repository.getTotalAgreedFees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalReceivedPayments: StateFlow<Double> = repository.getTotalReceivedPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allSessionsWithCase: StateFlow<List<SessionWithCase>> = repository.getAllSessionsWithCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getCaseFlow(caseId: Long): Flow<CaseEntity?> = repository.getCaseByIdFlow(caseId)
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = repository.getSessionsForCase(caseId)
    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>> = repository.getPaymentsForCase(caseId)
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = repository.getDocumentsForCase(caseId)

    suspend fun getCaseById(caseId: Long): CaseEntity? = repository.getCaseById(caseId)
    suspend fun getSessionsForCaseSync(caseId: Long): List<SessionEntity> = repository.getSessionsForCaseSync(caseId)
    suspend fun getPaymentsForCaseSync(caseId: Long): List<PaymentEntity> = repository.getPaymentsForCaseSync(caseId)
    suspend fun getDocumentsForCaseSync(caseId: Long): List<DocumentEntity> = repository.getDocumentsForCaseSync(caseId)

    fun saveCase(caseEntity: CaseEntity, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveCase(caseEntity)
            onSaved(id)
        }
    }

    fun deleteCase(caseEntity: CaseEntity, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCase(caseEntity)
            onDeleted()
        }
    }

    fun saveSession(session: SessionEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveSession(session)
            onSaved()
        }
    }

    fun deleteSession(session: SessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }

    fun addPayment(payment: PaymentEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addPayment(payment)
            onSaved()
        }
    }

    fun deletePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    fun addDocument(doc: DocumentEntity, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addDocument(doc)
            onSaved()
        }
    }

    fun deleteDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.deleteDocument(doc)
        }
    }
}
