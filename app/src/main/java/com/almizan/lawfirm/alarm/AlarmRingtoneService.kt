package com.almizan.lawfirm.alarm

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.*
import androidx.core.app.NotificationCompat
import com.almizan.lawfirm.R
import com.almizan.lawfirm.data.local.SettingsManager

class AlarmRingtoneService : Service() {

    private var ringtone: android.media.Ringtone? = null
    private var vibrator: Vibrator? = null

    companion object {
        const val CHANNEL_ID = "almizan_urgent_session_alarm"
        const val NOTIFICATION_ID = 9001
        const val ACTION_STOP_ALARM = "com.almizan.lawfirm.STOP_ALARM"
        var isRinging: Boolean = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopSelf()
            return START_NOT_STICKY
        }

        isRinging = true
        createNotificationChannel()

        val clientName = intent?.getStringExtra(SessionAlarmScheduler.EXTRA_CLIENT_NAME) ?: "موكل"
        val courtName = intent?.getStringExtra(SessionAlarmScheduler.EXTRA_COURT_NAME) ?: "المحكمة"
        val caseNumber = intent?.getStringExtra(SessionAlarmScheduler.EXTRA_CASE_NUMBER) ?: ""
        val requiredNext = intent?.getStringExtra(SessionAlarmScheduler.EXTRA_REQUIRED_NEXT) ?: ""
        val sessionDate = intent?.getLongExtra(SessionAlarmScheduler.EXTRA_SESSION_DATE, 0L) ?: 0L
        val sessionId = intent?.getLongExtra(SessionAlarmScheduler.EXTRA_SESSION_ID, 0L) ?: 0L

        val fullScreenIntent = Intent(this, AlarmFullScreenActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(SessionAlarmScheduler.EXTRA_SESSION_ID, sessionId)
            putExtra(SessionAlarmScheduler.EXTRA_CLIENT_NAME, clientName)
            putExtra(SessionAlarmScheduler.EXTRA_COURT_NAME, courtName)
            putExtra(SessionAlarmScheduler.EXTRA_CASE_NUMBER, caseNumber)
            putExtra(SessionAlarmScheduler.EXTRA_REQUIRED_NEXT, requiredNext)
            putExtra(SessionAlarmScheduler.EXTRA_SESSION_DATE, sessionDate)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            sessionId.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AlarmRingtoneService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            9999,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_justice_scale)
            .setContentTitle("تذكير عاجل بجلسة غداً - قضية رقم $caseNumber")
            .setContentText("الموكل: $clientName | $courtName")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(R.drawable.ic_judge_gavel, "إيقاف المنبه", stopPendingIntent)
            .build()

        startForeground(NOTIFICATION_ID, notification)
        startAlarmSoundAndVibration()

        try {
            startActivity(fullScreenIntent)
        } catch (_: Exception) {
        }

        return START_STICKY
    }

    private fun startAlarmSoundAndVibration() {
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ringtone = RingtoneManager.getRingtone(applicationContext, alarmUri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
                play()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val vibrationEnabled = SettingsManager(applicationContext).settings.value.vibrationEnabled
        if (vibrationEnabled) {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            val pattern = longArrayOf(0, 800, 400, 800, 400)
            vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.alarm_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.alarm_channel_desc)
            enableVibration(true)
            setSound(null, null)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        isRinging = false
        ringtone?.stop()
        vibrator?.cancel()
        super.onDestroy()
    }
}
