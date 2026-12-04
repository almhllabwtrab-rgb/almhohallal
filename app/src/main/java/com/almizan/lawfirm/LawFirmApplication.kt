package com.almizan.lawfirm

import android.app.Application
import com.almizan.lawfirm.data.local.AppDatabase

class LawFirmApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDatabase.getInstance(this)
    }
}
