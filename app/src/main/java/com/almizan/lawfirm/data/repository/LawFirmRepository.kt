package com.almizan.lawfirm.data.repository

import com.almizan.lawfirm.data.local.dao.CaseDao
import com.almizan.lawfirm.data.local.dao.DocumentDao
import com.almizan.lawfirm.data.local.dao.FeePaymentDao
import com.almizan.lawfirm.data.local.dao.LegalDeadlineDao
import com.almizan.lawfirm.data.local.dao.SessionDao
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.DocumentEntity
import com.almizan.lawfirm.data.local.entity.FeePaymentEntity
import com.almizan.lawfirm.data.local.entity.LegalDeadlineEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

class LawFirmRepository(
    private val caseDao: CaseDao,
    private val sessionDao: SessionDao,
    private val feePaymentDao: FeePaymentDao,
    private val documentDao: DocumentDao,
    private val legalDeadlineDao: LegalDeadlineDao
) {
    // القضايا
    fun getAllCases(): Flow<List<CaseEntity>> = caseDao.getAllCases()
    fun getCaseById(id: Long): Flow<CaseEntity?> = caseDao.getCaseById(id)
    suspend fun getCaseByIdSync(id: Long): CaseEntity? = caseDao.getCaseByIdSync(id)
    fun getActiveCasesCount(): Flow<Int> = caseDao.getActiveCasesCount()

    suspend fun saveCase(caseEntity: CaseEntity): Long {
        return if (caseEntity.id == 0L) {
            caseDao.insertCase(caseEntity)
        } else {
            caseDao.updateCase(caseEntity.copy(updatedAt = System.currentTimeMillis()))
            caseEntity.id
        }
    }

    suspend fun deleteCase(caseEntity: CaseEntity) = caseDao.deleteCase(caseEntity)

    // الجلسات
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>> =
        sessionDao.getSessionsForCase(caseId)

    fun getUpcomingSessions(fromMillis: Long): Flow<List<SessionEntity>> =
        sessionDao.getUpcomingSessions(fromMillis)

    suspend fun getAllScheduledAlarmSessions(nowMillis: Long): List<SessionEntity> =
        sessionDao.getAllScheduledAlarmSessions(nowMillis)

    suspend fun getSessionById(sessionId: Long): SessionEntity? =
        sessionDao.getSessionById(sessionId)

    suspend fun saveSession(session: SessionEntity): Long {
        return if (session.id == 0L) {
            sessionDao.insertSession(session)
        } else {
            sessionDao.updateSession(session)
            session.id
        }
    }

    suspend fun deleteSession(session: SessionEntity) = sessionDao.deleteSession(session)

    // المستندات
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>> =
        documentDao.getDocumentsForCase(caseId)

    suspend fun saveDocument(doc: DocumentEntity): Long = documentDao.insertDocument(doc)

    // الدفعات والأتعاب
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePaymentEntity>> =
        feePaymentDao.getPaymentsForCase(caseId)

    fun getTotalCollectedFees(): Flow<Double> = feePaymentDao.getTotalCollectedFees()
    fun getTotalAgreedFees(): Flow<Double> = feePaymentDao.getTotalAgreedFees()

    suspend fun savePayment(payment: FeePaymentEntity): Long =
        feePaymentDao.insertPayment(payment)

    suspend fun deletePayment(payment: FeePaymentEntity) =
        feePaymentDao.deletePayment(payment)

    // المواعيد والآجال القانونية
    fun getAllDeadlines(): Flow<List<LegalDeadlineEntity>> =
        legalDeadlineDao.getAllDeadlines()

    suspend fun saveDeadline(deadline: LegalDeadlineEntity): Long =
        legalDeadlineDao.insertDeadline(deadline)

    suspend fun deleteDeadline(deadline: LegalDeadlineEntity) =
        legalDeadlineDao.deleteDeadline(deadline)
}
