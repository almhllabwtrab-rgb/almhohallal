package com.almizan.lawfirm.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.almizan.lawfirm.data.local.dao.CaseDao
import com.almizan.lawfirm.data.local.dao.DocumentDao
import com.almizan.lawfirm.data.local.dao.PaymentDao
import com.almizan.lawfirm.data.local.dao.SessionDao
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.DocumentEntity
import com.almizan.lawfirm.data.local.entity.PaymentEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

@Database(
    entities = [
        CaseEntity::class,
        SessionEntity::class,
        PaymentEntity::class,
        DocumentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlMizanDatabase : RoomDatabase() {
    abstract fun caseDao(): CaseDao
    abstract fun sessionDao(): SessionDao
    abstract fun paymentDao(): PaymentDao
    abstract fun documentDao(): DocumentDao

    companion object {
        const val DB_NAME = "almizan_law_firm.db"

        @Volatile
        private var INSTANCE: AlMizanDatabase? = null

        fun getInstance(context: Context): AlMizanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlMizanDatabase::class.java,
                    DB_NAME
                )
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun closeAndClearInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }

        private class SeedDatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }
        }

        private suspend fun populateInitialData(db: AlMizanDatabase) {
            val todayEpoch = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val tomorrowEpoch = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val dayAfterEpoch = LocalDate.now().plusDays(3).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val c1 = db.caseDao().insertCase(
                CaseEntity(
                    caseNumber = "412",
                    caseYear = "2026",
                    caseType = "تجاري",
                    courtName = "المحكمة التجارية الابتدائية",
                    circuitChamber = "الدائرة التجارية الثانية",
                    clientName = "شركة الأفق للتجارة والمقاولات",
                    clientPhone = "770123456",
                    clientRole = "مدعي",
                    opponentName = "مؤسسة البناء الحديث",
                    opponentLawyer = "أ. سامي الحداد",
                    subject = "مطالبة مالية بقيمة عقد توريد مواد بناء وتعويض عن التأخير",
                    status = "متداولة",
                    agreedFees = 15000.0,
                    notes = "العقد موثق ومرفق كشف حساب معتمد"
                )
            )
            val c2 = db.caseDao().insertCase(
                CaseEntity(
                    caseNumber = "189",
                    caseYear = "2026",
                    caseType = "أحوال شخصية",
                    courtName = "محكمة الأحوال الشخصية",
                    circuitChamber = "الدائرة الأولى",
                    clientName = "سارة عبد الله المنصور",
                    clientPhone = "771987654",
                    clientRole = "مدعي",
                    opponentName = "خالد محمود السالم",
                    subject = "دعوى نفقة وحضانة وتثبيت أجر مسكن",
                    status = "متداولة",
                    agreedFees = 5000.0
                )
            )
            val c3 = db.caseDao().insertCase(
                CaseEntity(
                    caseNumber = "77",
                    caseYear = "2026",
                    caseType = "مواريث",
                    courtName = "المحكمة المدنية الكلية",
                    circuitChamber = "دائرة التركات والمواريث",
                    clientName = "ورثة المرحوم عبد الرحمن القاضي",
                    clientPhone = "773456789",
                    clientRole = "مدعي",
                    opponentName = "عمر عبد الرحمن القاضي",
                    subject = "قسمة إجبار تركة عقارية وتصفية حسابات الإيجارات",
                    status = "متداولة",
                    agreedFees = 12000.0
                )
            )

            db.sessionDao().insertSession(
                SessionEntity(
                    caseId = c1,
                    sessionDateEpoch = todayEpoch,
                    sessionTimeText = "09:30 ص",
                    whatHappened = "حضر وكيل المدعي وقدم حافظة مستندات، وطلب وكيل المدعى عليه أجلاً للاطلاع والرد.",
                    requiredForNext = "تقديم مذكرة تعقيبية ختامية وإرفاق أصل فواتير الاستلام الموقعة.",
                    nextSessionDateEpoch = tomorrowEpoch,
                    isCompleted = false
                )
            )
            db.sessionDao().insertSession(
                SessionEntity(
                    caseId = c2,
                    sessionDateEpoch = todayEpoch,
                    sessionTimeText = "11:00 ص",
                    whatHappened = "قررت المحكمة إحالة ملف التحري عن دخل المدعى عليه إلى جهة عمله.",
                    requiredForNext = "متابعة ورود إفادة جهة العمل وإحضار شاهدي إثبات.",
                    isCompleted = false
                )
            )
            db.sessionDao().insertSession(
                SessionEntity(
                    caseId = c3,
                    sessionDateEpoch = dayAfterEpoch,
                    sessionTimeText = "10:00 ص",
                    whatHappened = "ندب خبير هندسي لمعاينة العقارات وتثمينها.",
                    requiredForNext = "سداد أمانة الخبير وتقديم صكوك الملكية الأصلية.",
                    isCompleted = false
                )
            )

            db.paymentDao().insertPayment(
                PaymentEntity(
                    caseId = c1,
                    amount = 8000.0,
                    paymentMethod = "تحويل بنكي",
                    receiptNumber = "REC-101",
                    notes = "دفعة مقدمة عند توقيع عقد الأتعاب"
                )
            )
            db.paymentDao().insertPayment(
                PaymentEntity(
                    caseId = c2,
                    amount = 3000.0,
                    paymentMethod = "نقدي",
                    receiptNumber = "REC-102",
                    notes = "دفعة أولى"
                )
            )
            db.paymentDao().insertPayment(
                PaymentEntity(
                    caseId = c3,
                    amount = 6000.0,
                    paymentMethod = "نقدي",
                    receiptNumber = "REC-103",
                    notes = "مقدم أتعاب"
                )
            )
        }
    }
}
