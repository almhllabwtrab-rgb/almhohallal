package com.almizan.lawfirm.data.local.dao

import androidx.room.*
import com.almizan.lawfirm.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY addedAt DESC")
    fun getDocumentsForCase(caseId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY addedAt DESC")
    suspend fun getDocumentsForCaseSync(caseId: Long): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Delete
    suspend fun deleteDocument(doc: DocumentEntity)
}
