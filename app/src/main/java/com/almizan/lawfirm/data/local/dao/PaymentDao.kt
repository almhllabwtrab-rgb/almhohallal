package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY paymentDateEpoch DESC")
    fun getPaymentsForCase(caseId: Long): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE caseId = :caseId ORDER BY paymentDateEpoch DESC")
    suspend fun getPaymentsForCaseSync(caseId: Long): List<PaymentEntity>

    @Query("SELECT * FROM payments ORDER BY paymentDateEpoch DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments WHERE caseId = :caseId")
    fun getTotalPaidForCase(caseId: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments")
    fun getTotalReceivedPayments(): Flow<Double>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)
}
