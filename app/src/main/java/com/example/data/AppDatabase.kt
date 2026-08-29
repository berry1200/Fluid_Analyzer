package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.FluidDao
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import com.example.data.model.OutputLog
import com.example.data.model.Shift
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [
        ClientSettings::class,
        Shift::class,
        OutputLog::class,
        Caregiver::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fluidDao(): FluidDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fluid_tracker_database"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.fluidDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: FluidDao) {
                // Default settings
                dao.saveSettings(
                    ClientSettings(
                        id = 1,
                        clientName = "Alex Rivera",
                        parentPhone = "+1 (555) 234-5678",
                        alertThresholdMl = 1000,
                        lastPdfExportDate = System.currentTimeMillis() - (2 * 24 * 60 * 60 * 1000L), // 2 days ago
                        adminPin = "1234",
                        shiftStartHour = 8,
                        shiftStartMinute = 0
                    )
                )

                // Default caregiver roster
                dao.insertCaregiver(Caregiver(name = "Sarah J.", initials = "SJ"))
                dao.insertCaregiver(Caregiver(name = "Mark T.", initials = "MT"))
                dao.insertCaregiver(Caregiver(name = "Elena R.", initials = "ER"))
                dao.insertCaregiver(Caregiver(name = "David K.", initials = "DK"))

                // Create initial active shift starting at today 08:00 AM
                val cal = Calendar.getInstance()
                val now = cal.timeInMillis
                cal.set(Calendar.HOUR_OF_DAY, 8)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)

                // If currently before 8 AM, the shift started yesterday at 8 AM
                if (now < cal.timeInMillis) {
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                }
                val shiftStart = cal.timeInMillis
                cal.add(Calendar.HOUR_OF_DAY, 24)
                val shiftEnd = cal.timeInMillis

                val currentShiftId = dao.insertShift(
                    Shift(
                        startTime = shiftStart,
                        endTime = shiftEnd,
                        isActive = true,
                        alertSent = false
                    )
                )

                // Pre-populate realistic demonstration logs for current shift and past shifts to support immediate preview, charts & PDF validation
                val pastCal = Calendar.getInstance()
                pastCal.timeInMillis = shiftStart
                
                // Demo entries for current shift
                dao.insertLog(
                    OutputLog(
                        shiftId = currentShiftId,
                        timestamp = shiftStart + (2 * 3600 * 1000L),
                        urineMl = 250,
                        urineColor = "Pale Yellow",
                        stomaMl = 0,
                        stomaType = "",
                        caregiverName = "Sarah J.",
                        type = "Urine"
                    )
                )
                dao.insertLog(
                    OutputLog(
                        shiftId = currentShiftId,
                        timestamp = shiftStart + (5 * 3600 * 1000L),
                        urineMl = 0,
                        urineColor = "",
                        stomaMl = 180,
                        stomaType = "Liquid",
                        caregiverName = "Sarah J.",
                        type = "Stoma"
                    )
                )
                dao.insertLog(
                    OutputLog(
                        shiftId = currentShiftId,
                        timestamp = shiftStart + (8 * 3600 * 1000L),
                        urineMl = 200,
                        urineColor = "Clear",
                        stomaMl = 0,
                        stomaType = "",
                        caregiverName = "Mark T.",
                        type = "Urine"
                    )
                )
                dao.insertLog(
                    OutputLog(
                        shiftId = currentShiftId,
                        timestamp = shiftStart + (11 * 3600 * 1000L),
                        urineMl = 0,
                        urineColor = "",
                        stomaMl = 120,
                        stomaType = "Loose",
                        caregiverName = "Mark T.",
                        type = "Stoma"
                    )
                )

                // Demo past shifts for the past few days for the PDF & visual chart
                val demoHistoryDays = listOf(
                    Triple(500, "Pale Yellow", Pair(350, "Liquid")),    // Day -3 (850ml) -> Sarah J.
                    Triple(700, "Dark", Pair(450, "Loose")),            // Day -2 (1150ml - ALERT!) -> Mark T.
                    Triple(600, "Clear", Pair(320, "Formed")),          // Day -1 (920ml) -> Sarah J.
                    Triple(480, "Pale Yellow", Pair(290, "Formed")),    // Day -4 (770ml) -> Elena R.
                    Triple(650, "Blood-tinged", Pair(420, "Loose")),    // Day -5 (1070ml - ALERT!) -> David K.
                    Triple(520, "Clear", Pair(310, "Liquid"))           // Day -6 (830ml) -> Sarah J.
                )

                demoHistoryDays.forEachIndexed { index, data ->
                    val dayOffset = -(index + 1)
                    val dCal = Calendar.getInstance()
                    dCal.timeInMillis = shiftStart
                    dCal.add(Calendar.DAY_OF_YEAR, dayOffset)
                    val pStart = dCal.timeInMillis
                    dCal.add(Calendar.HOUR_OF_DAY, 24)
                    val pEnd = dCal.timeInMillis

                    val totalMl = data.first + data.third.first
                    val isAlert = totalMl >= 1000
                    val cg = if (index % 2 == 0) "Sarah J." else "Mark T."

                    val pastShiftId = dao.insertShift(
                        Shift(
                            startTime = pStart,
                            endTime = pEnd,
                            signedOffBy = cg,
                            isActive = false,
                            alertSent = isAlert
                        )
                    )

                    // Logs for this past shift
                    dao.insertLog(
                        OutputLog(
                            shiftId = pastShiftId,
                            timestamp = pStart + (4 * 3600 * 1000L),
                            urineMl = data.first,
                            urineColor = data.second,
                            stomaMl = 0,
                            stomaType = "",
                            caregiverName = cg,
                            type = "Urine"
                        )
                    )
                    dao.insertLog(
                        OutputLog(
                            shiftId = pastShiftId,
                            timestamp = pStart + (10 * 3600 * 1000L),
                            urineMl = 0,
                            urineColor = "",
                            stomaMl = data.third.first,
                            stomaType = data.third.second,
                            caregiverName = cg,
                            type = "Stoma"
                        )
                    )
                }
            }
        }
    }
}
