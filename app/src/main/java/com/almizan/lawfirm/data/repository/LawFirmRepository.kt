package com.almizan.lawfirm.data.repository

import com.almizan.lawfirm.data.local.dao.CaseDao
import com.almizan.lawfirm.data.local.dao.DocumentDao
import com.almizan.lawfirm.data.local.dao.PaymentDao
import com.almizan.lawfirm.data.local.dao.SessionDao
import com.almizan.lawfirm.data.local.entity.*
import kotlinx.coroutines.flow.Flow

class LawFirmRepository(
    private val caseDao: CaseDao,
    private val sessionDao: SessionDao,
    private val paymentDao: PaymentDao,
    private val documentDao: DocumentDao
) {
    fun getAllCases(): Flow<List<CaseEntity>> = caseDao.getAllCases()
    fun searchCases(query: String): Flow<List<CaseEntity>> = caseDao.searchCases(query)
    fun getCaseByIdFlow(id: Long): Flow<CaseEntity?> = caseDao.getCaseByIdFlow(id)
    suspend fun getCaseById(id: Long): CaseEntity? = caseDao.getCaseById(id)
    suspend fun saveCase(caseEntity: CaseEntity): Long {
        return if (caseEntity.id == 0L) {
            caseDao.insertCase(caseEntity)
        } else {
            caseDao.updateCase(caseEntity.copy(updatedAt = System.currentTimeMillis()))
            caseEntity.id
        }
    }
    suspend fun deleteCase(caseEntity: CaseEntity) = caseDao.deleteCase(caseEntity)

    fun getTotalCasesCount(): Flow<Int> = caseDao.getTotalCasesCount()
    fun getActiveCasesCount(): Flow<Int> = caseDao.getActiveCasesCount()
    fun getTotalAgreedFees(): Flow<Double> = caseDao.getTotalAgreedFees()
    fun getTotalReceivedPayments(): Flow<Double> = paymentDao.getTotalReceivedPayments()

    fun getAllSessionsWithCase(): Flow<List<SessionWithCase>> = sessionDao.getAllSessionsWithCase()
    fun getUpcomingSessionsWithCase(fromEpoch: Long): Flow<List<SessionWithCase>> =
        sessionDao.getUpcomingSessionsWithCase(fromEpoch)
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> = sessionDao.getSessionsForCase(caseId)
    suspend fun getSessionsForCaseSync(caseId: Long): List<SessionEntity> = sessionDao.getSessionsForCaseSync(caseId)
    suspend fun saveSession(session: SessionEntity): Long {
        return if (session.id == 0L) {
            sessionDao.insertSession(session)
        } else {
            sessionDao.updateSession(session)
            session.id
        }
    }
    suspend fun deleteSession(session: SessionEntity) = sessionDao.deleteSession(session)

    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>> = paymentDao.getPaymentsForCase(caseId)
    suspend fun getPaymentsForCaseSync(caseId: Long): List<PaymentEntity> = paymentDao.getPaymentsForCaseSync(caseId)
    fun getAllPayments(): Flow<List<PaymentEntity>> = paymentDao.getAllPayments()
    fun getTotalPaidForCase(caseId: Long): Flow<Double> = paymentDao.getTotalPaidForCase(caseId)
    suspend fun addPayment(payment: PaymentEntity): Long = paymentDao.insertPayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = paymentDao.deletePayment(payment)

    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> = documentDao.getDocumentsForCase(caseId)
    suspend fun getDocumentsForCaseSync(caseId: Long): List<DocumentEntity> = documentDao.getDocumentsForCaseSync(caseId)
    suspend fun addDocument(doc: DocumentEntity): Long = documentDao.insertDocument(doc)
    suspend fun deleteDocument(doc: DocumentEntity) = documentDao.deleteDocument(doc)
}
