package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY createdAt DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    fun getCaseById(caseId: Long): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseByIdSync(caseId: Long): CaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity): Long

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)

    @Delete
    suspend fun deleteCase(caseEntity: CaseEntity)

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'متداولة'")
    fun getActiveCasesCount(): Flow<Int>
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateMillis DESC")
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE sessionDateMillis >= :fromMillis ORDER BY sessionDateMillis ASC")
    fun getUpcomingSessions(fromMillis: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE alarmEnabled = 1 AND sessionDateMillis > :nowMillis")
    suspend fun getAllScheduledAlarmSessions(nowMillis: Long): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Delete
    suspend fun deleteSession(session: SessionEntity)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY addedAt DESC")
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Delete
    suspend fun deleteDocument(doc: DocumentEntity)
}

@Dao
interface FeePaymentDao {
    @Query("SELECT * FROM fee_payments WHERE caseId = :caseId ORDER BY paymentDateMillis DESC")
    fun getPaymentsForCase(caseId: Long): Flow<List<FeePaymentEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM fee_payments")
    fun getTotalCollectedFees(): Flow<Double>

    @Query("SELECT COALESCE(SUM(totalAgreedFee), 0.0) FROM cases")
    fun getTotalAgreedFees(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: FeePaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: FeePaymentEntity)
}

@Dao
interface LegalDeadlineDao {
    @Query("SELECT * FROM legal_deadlines ORDER BY deadlineDateMillis ASC")
    fun getAllDeadlines(): Flow<List<LegalDeadlineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: LegalDeadlineEntity): Long

    @Delete
    suspend fun deleteDeadline(deadline: LegalDeadlineEntity)
}
