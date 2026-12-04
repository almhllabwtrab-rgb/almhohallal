package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.CaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY updatedAt DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :id")
    fun getCaseByIdFlow(id: Long): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseById(id: Long): CaseEntity?

    @Query("SELECT * FROM cases WHERE caseNumber LIKE '%' || :query || '%' OR clientName LIKE '%' || :query || '%' OR opponentName LIKE '%' || :query || '%' OR courtName LIKE '%' || :query || '%' OR caseType LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchCases(query: String): Flow<List<CaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity): Long

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)

    @Delete
    suspend fun deleteCase(caseEntity: CaseEntity)

    @Query("SELECT COUNT(*) FROM cases")
    fun getTotalCasesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'متداولة'")
    fun getActiveCasesCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(agreedFees), 0.0) FROM cases")
    fun getTotalAgreedFees(): Flow<Double>
}
