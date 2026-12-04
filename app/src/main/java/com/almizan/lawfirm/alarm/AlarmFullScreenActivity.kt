package com.almizan.lawfirm.alarm

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.almizan.lawfirm.data.local.SettingsManager
import com.almizan.lawfirm.ui.screens.AlarmFullScreenUI
import com.almizan.lawfirm.ui.theme.AlMizanLawFirmTheme
import java.text.SimpleDateFormat
import java.util.*

class AlarmFullScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        turnScreenOnAndKeyguard()

        val darkMode = SettingsManager(this).settings.value.darkModeEnabled
        val clientName = intent.getStringExtra(SessionAlarmScheduler.EXTRA_CLIENT_NAME) ?: "غير محدد"
        val courtName = intent.getStringExtra(SessionAlarmScheduler.EXTRA_COURT_NAME) ?: "غير محدد"
        val caseNumber = intent.getStringExtra(SessionAlarmScheduler.EXTRA_CASE_NUMBER) ?: "غير محدد"
        val requiredNext = intent.getStringExtra(SessionAlarmScheduler.EXTRA_REQUIRED_NEXT) ?: "لا يوجد ملاحظات"
        val sessionDateMillis = intent.getLongExtra(SessionAlarmScheduler.EXTRA_SESSION_DATE, 0L)

        val dateStr = if (sessionDateMillis > 0) {
            SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar")).format(Date(sessionDateMillis))
        } else "غداً صباحاً"

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlMizanLawFirmTheme(darkTheme = darkMode) {
                    AlarmFullScreenUI(
                        caseNumber = caseNumber,
                        clientName = clientName,
                        courtName = courtName,
                        sessionDateText = dateStr,
                        requiredForNext = requiredNext,
                        onDismiss = {
                            stopService(Intent(this, AlarmRingtoneService::class.java))
                            finish()
                        },
                        onSnooze30Min = {
                            stopService(Intent(this, AlarmRingtoneService::class.java))
                            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                            val snoozeTime = System.currentTimeMillis() + 30 * 60 * 1000L
                            val snoozeIntent = Intent(this, SessionAlarmReceiver::class.java).apply {
                                putExtras(intent)
                            }
                            val pi = PendingIntent.getBroadcast(
                                this,
                                8888,
                                snoozeIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(snoozeTime, pi), pi)
                            finish()
                        }
                    )
                }
            }
        }
    }

    private fun turnScreenOnAndKeyguard() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }
}
