package com.almizan.lawfirm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import java.util.Calendar
import java.util.concurrent.TimeUnit

object SessionAlarmScheduler {

    const val EXTRA_SESSION_ID = "extra_session_id"
    const val EXTRA_CLIENT_NAME = "extra_client_name"
    const val EXTRA_COURT_NAME = "extra_court_name"
    const val EXTRA_CASE_NUMBER = "extra_case_number"
    const val EXTRA_REQUIRED_NEXT = "extra_required_next"
    const val EXTRA_SESSION_DATE = "extra_session_date"

    fun scheduleSessionAlarm(context: Context, session: SessionEntity, caseEntity: CaseEntity) {
        if (!session.alarmEnabled) {
            cancelSessionAlarm(context, session.id)
            return
        }

        val triggerCalendar = Calendar.getInstance().apply {
            timeInMillis = session.sessionDateMillis
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, session.alarmHour)
            set(Calendar.MINUTE, session.alarmMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val triggerTimeMillis = triggerCalendar.timeInMillis
        val now = System.currentTimeMillis()
        if (triggerTimeMillis <= now) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SESSION_ID, session.id)
            putExtra(EXTRA_CLIENT_NAME, caseEntity.clientName)
            putExtra(EXTRA_COURT_NAME, "${caseEntity.courtName} - ${caseEntity.circuit}")
            putExtra(EXTRA_CASE_NUMBER, caseEntity.caseNumber)
            putExtra(EXTRA_REQUIRED_NEXT, session.requiredForNext.ifBlank { "مراجعة ملف القضية والجاهزية للجلسة" })
            putExtra(EXTRA_SESSION_DATE, session.sessionDateMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            session.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTimeMillis, pendingIntent)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
                }
            } else {
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTimeMillis, pendingIntent)
        }

        val delay = triggerTimeMillis - now
        val workData = workDataOf(
            EXTRA_SESSION_ID to session.id,
            EXTRA_CLIENT_NAME to caseEntity.clientName,
            EXTRA_COURT_NAME to "${caseEntity.courtName} - ${caseEntity.circuit}",
            EXTRA_CASE_NUMBER to caseEntity.caseNumber,
            EXTRA_REQUIRED_NEXT to session.requiredForNext,
            EXTRA_SESSION_DATE to session.sessionDateMillis
        )
        val workRequest = OneTimeWorkRequestBuilder<SessionAlarmWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .addTag("session_alarm_${session.id}")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "session_alarm_work_${session.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelSessionAlarm(context: Context, sessionId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SessionAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            sessionId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
        WorkManager.getInstance(context).cancelUniqueWork("session_alarm_work_$sessionId")
    }
}
