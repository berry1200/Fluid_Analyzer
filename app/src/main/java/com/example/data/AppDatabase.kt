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
                // Default settings configuration
                dao.saveSettings(
                    ClientSettings(
                        id = 1,
                        clientName = "Alex Rivera",
                        parentPhone = "+1 (555) 234-5678",
                        alertThresholdMl = 1000,
                        lastPdfExportDate = null,
                        adminPin = "1234",
                        shiftStartHour = 8,
                        shiftStartMinute = 0
                    )
                )

                // Baseline caregiver roster
                dao.insertCaregiver(Caregiver(name = "Sarah J.", initials = "SJ"))
                dao.insertCaregiver(Caregiver(name = "Mark T.", initials = "MT"))
                dao.insertCaregiver(Caregiver(name = "Elena R.", initials = "ER"))
                dao.insertCaregiver(Caregiver(name = "David K.", initials = "DK"))

                // Initialize clean active shift starting at today 08:00 AM
                val cal = Calendar.getInstance()
                val now = cal.timeInMillis
                cal.set(Calendar.HOUR_OF_DAY, 8)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)

                if (now < cal.timeInMillis) {
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                }
                val shiftStart = cal.timeInMillis
                cal.add(Calendar.HOUR_OF_DAY, 24)
                val shiftEnd = cal.timeInMillis

                dao.insertShift(
                    Shift(
                        startTime = shiftStart,
                        endTime = shiftEnd,
                        isActive = true,
                        alertSent = false
                    )
                )
            }
        }
    }
}
