package com.almizan.lawfirm.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.almizan.lawfirm.data.local.dao.*
import com.almizan.lawfirm.data.local.entity.*

@Database(
    entities = [
        CaseEntity::class,
        SessionEntity::class,
        DocumentEntity::class,
        FeePaymentEntity::class,
        LegalDeadlineEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun caseDao(): CaseDao
    abstract fun sessionDao(): SessionDao
    abstract fun documentDao(): DocumentDao
    abstract fun feePaymentDao(): FeePaymentDao
    abstract fun legalDeadlineDao(): LegalDeadlineDao

    companion object {
        const val DATABASE_NAME = "almizan_law_firm.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeAndReset() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
