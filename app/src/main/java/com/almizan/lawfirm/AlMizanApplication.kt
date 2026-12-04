package com.almizan.lawfirm

import android.app.Application
import com.almizan.lawfirm.data.local.db.AlMizanDatabase
import com.almizan.lawfirm.data.repository.LawFirmRepository

class AlMizanApplication : Application() {
    val database: AlMizanDatabase by lazy { AlMizanDatabase.getInstance(this) }
    val repository: LawFirmRepository by lazy {
        LawFirmRepository(
            caseDao = database.caseDao(),
            sessionDao = database.sessionDao(),
            paymentDao = database.paymentDao(),
            documentDao = database.documentDao()
        )
    }
}
