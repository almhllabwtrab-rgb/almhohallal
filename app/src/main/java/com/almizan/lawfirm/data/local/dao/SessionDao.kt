package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.SessionEntity
import com.almizan.lawfirm.data.local.entity.SessionWithCase
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY sessionDateEpoch ASC")
    fun getAllSessionsWithCase(): Flow<List<SessionWithCase>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE sessionDateEpoch >= :fromEpoch ORDER BY sessionDateEpoch ASC")
    fun getUpcomingSessionsWithCase(fromEpoch: Long): Flow<List<SessionWithCase>>

    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateEpoch DESC")
    fun getSessionsForCase(caseId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE caseId = :caseId ORDER BY sessionDateEpoch DESC")
    suspend fun getSessionsForCaseSync(caseId: Long): List<SessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Delete
    suspend fun deleteSession(session: SessionEntity)
}
