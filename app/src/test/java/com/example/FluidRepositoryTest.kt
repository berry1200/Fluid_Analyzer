package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.FluidRepository
import com.example.data.model.Caregiver
import com.example.data.model.ClientSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class FluidRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: FluidRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FluidRepository(database.fluidDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `test shift creation, log entry and threshold alert trigger`() = runBlocking {
        // Setup initial settings
        repository.saveSettings(
            ClientSettings(
                clientName = "Alex Rivera",
                parentPhone = "+1 (555) 234-5678",
                alertThresholdMl = 1000
            )
        )
        repository.addCaregiver("Sarah J.", "SJ")

        val activeShift = repository.ensureActiveShift()
        assertNotNull(activeShift)
        assertTrue(activeShift.isActive)

        // Log 1: Urine 600ml
        val alert1 = repository.saveOutputLog(
            type = "Urine",
            amountMl = 600,
            characteristic = "Pale Yellow",
            caregiverName = "Sarah J."
        )
        assertEquals(null, alert1) // 600 < 1000, no alert yet

        // Log 2: Stoma 450ml -> Total becomes 1050ml (exceeds 1000ml)
        val alert2 = repository.saveOutputLog(
            type = "Stoma",
            amountMl = 450,
            characteristic = "Liquid",
            caregiverName = "Sarah J."
        )
        assertNotNull(alert2)
        assertEquals(1050, alert2!!.currentTotalMl)
        assertEquals(1000, alert2.thresholdMl)

        // Check recent logs
        val recentLogs = repository.recentLogs.first()
        assertEquals(2, recentLogs.size)
    }

    @Test
    fun `test shift sign off lifecycle`() = runBlocking {
        repository.saveSettings(ClientSettings())
        val shift1 = repository.ensureActiveShift()

        repository.signOffShift("Mark T.")

        val allShifts = repository.allShifts.first()
        assertEquals(2, allShifts.size)
        // First shift is marked inactive and signed off
        val closedShift = allShifts.find { it.id == shift1.id }
        assertNotNull(closedShift)
        assertEquals(false, closedShift!!.isActive)
        assertEquals("Mark T.", closedShift.signedOffBy)
    }
}
