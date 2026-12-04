package com.almizan.lawfirm.alarm

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class SessionAlarmWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (AlarmRingtoneService.isRinging) return Result.success()

        val serviceIntent = Intent(appContext, AlarmRingtoneService::class.java).apply {
            putExtra(SessionAlarmScheduler.EXTRA_SESSION_ID, inputData.getLong(SessionAlarmScheduler.EXTRA_SESSION_ID, 0L))
            putExtra(SessionAlarmScheduler.EXTRA_CLIENT_NAME, inputData.getString(SessionAlarmScheduler.EXTRA_CLIENT_NAME))
            putExtra(SessionAlarmScheduler.EXTRA_COURT_NAME, inputData.getString(SessionAlarmScheduler.EXTRA_COURT_NAME))
            putExtra(SessionAlarmScheduler.EXTRA_CASE_NUMBER, inputData.getString(SessionAlarmScheduler.EXTRA_CASE_NUMBER))
            putExtra(SessionAlarmScheduler.EXTRA_REQUIRED_NEXT, inputData.getString(SessionAlarmScheduler.EXTRA_REQUIRED_NEXT))
            putExtra(SessionAlarmScheduler.EXTRA_SESSION_DATE, inputData.getLong(SessionAlarmScheduler.EXTRA_SESSION_DATE, 0L))
        }
        ContextCompat.startForegroundService(appContext, serviceIntent)
        return Result.success()
    }
}
