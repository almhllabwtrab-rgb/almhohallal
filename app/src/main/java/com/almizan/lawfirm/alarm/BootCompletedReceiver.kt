package com.almizan.lawfirm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.almizan.lawfirm.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_QUICKBOOT_POWERON) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val sessions = db.sessionDao().getAllScheduledAlarmSessions(System.currentTimeMillis())
                    for (session in sessions) {
                        val caseEntity = db.caseDao().getCaseByIdSync(session.caseId)
                        if (caseEntity != null) {
                            SessionAlarmScheduler.scheduleSessionAlarm(context, session, caseEntity)
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
