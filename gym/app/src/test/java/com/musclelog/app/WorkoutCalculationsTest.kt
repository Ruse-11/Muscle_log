package com.musclelog.app

import com.musclelog.app.domain.model.ExerciseSessionHistoryItem
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.util.WorkoutCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutCalculationsTest {

    @Test
    fun `volume excludes warmup sets`() {
        val sets = listOf(
            SetEntry(1, 1, 1, reps = 10, weightKg = 40.0, isWarmup = true, completedAt = 100L),
            SetEntry(2, 1, 2, reps = 8, weightKg = 80.0, isWarmup = false, completedAt = 200L),
            SetEntry(3, 1, 3, reps = 8, weightKg = 80.0, isWarmup = false, completedAt = 300L)
        )
        assertEquals(1280.0, WorkoutCalculations.calculateVolumeKg(sets), 0.001)
    }

    @Test
    fun `epley 1rm handles single rep and multi rep`() {
        assertEquals(100.0, WorkoutCalculations.calculateEstimated1RmKg(100.0, 1), 0.001)
        assertEquals(120.0, WorkoutCalculations.calculateEstimated1RmKg(100.0, 6), 0.001)
        assertEquals(0.0, WorkoutCalculations.calculateEstimated1RmKg(100.0, 0), 0.001)
    }

    @Test
    fun `pr calculation picks heaviest working weight and best session volume`() {
        val session1 = ExerciseSessionHistoryItem(
            sessionId = 1,
            date = "2026-11-01",
            startedAt = 1000L,
            notes = null,
            sets = listOf(
                SetEntry(1, 1, 1, reps = 10, weightKg = 100.0, isWarmup = true, completedAt = 1L),
                SetEntry(2, 1, 2, reps = 10, weightKg = 60.0, isWarmup = false, completedAt = 2L),
                SetEntry(3, 1, 3, reps = 10, weightKg = 60.0, isWarmup = false, completedAt = 3L)
            ),
            totalVolumeKg = 1200.0,
            maxWeightKg = 60.0,
            estimated1RmKg = 80.0
        )
        val session2 = ExerciseSessionHistoryItem(
            sessionId = 2,
            date = "2026-11-05",
            startedAt = 2000L,
            notes = null,
            sets = listOf(
                SetEntry(4, 2, 1, reps = 3, weightKg = 85.0, isWarmup = false, completedAt = 4L)
            ),
            totalVolumeKg = 255.0,
            maxWeightKg = 85.0,
            estimated1RmKg = 93.5
        )
        val prs = WorkoutCalculations.computePRs(listOf(session1, session2))
        assertEquals(85.0, prs.heaviestWeightKg!!, 0.001)
        assertEquals(3, prs.heaviestWeightReps)
        assertEquals("2026-11-05", prs.heaviestWeightDate)
        assertEquals(1200.0, prs.bestSessionVolumeKg!!, 0.001)
        assertEquals("2026-11-01", prs.bestSessionVolumeDate)
    }

    @Test
    fun `weight unit conversions round trip cleanly`() {
        val kg = 100.0
        val lb = WeightUnit.LB.fromKg(kg)
        assertEquals(220.462, lb, 0.01)
        assertEquals(100.0, WeightUnit.LB.toKg(lb), 0.001)
        assertEquals("100 kg", WeightUnit.KG.formatWithUnit(kg))
        assertEquals("220.5 lb", WeightUnit.LB.formatWithUnit(kg))
    }

    @Test
    fun `validation bounds match specification`() {
        assertTrue(WorkoutCalculations.isValidReps(0))
        assertTrue(WorkoutCalculations.isValidReps(999))
        assertFalse(WorkoutCalculations.isValidReps(-1))
        assertFalse(WorkoutCalculations.isValidReps(1000))

        assertTrue(WorkoutCalculations.isValidWeightKg(0.0))
        assertTrue(WorkoutCalculations.isValidWeightKg(1000.0))
        assertFalse(WorkoutCalculations.isValidWeightKg(-0.1))
        assertFalse(WorkoutCalculations.isValidWeightKg(1000.1))

        assertNotNull(WorkoutCalculations.validateExerciseNameError("   "))
        assertNotNull(WorkoutCalculations.validateExerciseNameError("a".repeat(61)))
        assertNull(WorkoutCalculations.validateExerciseNameError("Incline Dumbbell Press"))
    }
}
