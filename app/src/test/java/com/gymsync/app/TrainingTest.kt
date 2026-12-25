package com.gymsync.app

import com.gymsync.app.data.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class TrainingTest {
    private val wednesday = LocalDate.of(2025, 3, 19)

    private fun workout(day: LocalDate, name: String = "Push day", kg: Double = 50.0) = Workout(
        name, day.atTime(18, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), 40,
        listOf(ExerciseLog("bench-press", listOf(SetEntry(kg, 8, true), SetEntry(kg, 6, true), SetEntry(kg, 6, false)))),
    )

    @Test fun `week starts on Monday`() {
        val state = AppState(history = listOf(workout(wednesday.minusDays(2)), workout(wednesday), workout(wednesday.minusDays(3))))
        assertEquals(listOf(40, 0, 40, 0, 0, 0, 0), state.weekMinutes(wednesday))
        assertEquals(2, state.workoutsThisWeek(wednesday))
    }

    @Test fun `an empty week so far keeps the streak, a missed week ends it`() {
        val state = AppState(history = listOf(1L, 2L, 4L).map { workout(wednesday.minusWeeks(it)) })
        assertEquals(2, state.weekStreak(wednesday))
        assertEquals(3, state.copy(history = state.history + workout(wednesday)).weekStreak(wednesday))
        assertEquals(0, AppState().weekStreak(wednesday))
    }

    @Test fun `only finished sets count towards the weight lifted`() {
        val state = AppState(history = listOf(workout(wednesday), workout(wednesday.minusMonths(1))))
        assertEquals(700.0, state.monthVolume(wednesday), 0.0)
    }

    @Test fun `plans take turns and skip workouts that aren't plans`() {
        assertEquals("Push day", AppState().nextPlan().name)
        assertEquals("Pull day", AppState(history = listOf(workout(wednesday), workout(wednesday.plusDays(1), "Squat"))).nextPlan().name)
        assertEquals("Push day", AppState(history = listOf(workout(wednesday, "Full body"))).nextPlan().name)
    }

    @Test fun `a new workout starts from last time's weights`() {
        val state = AppState(history = listOf(workout(wednesday, kg = 60.0))).start("Push day", listOf("bench-press"), 0)
        assertEquals(listOf(SetEntry(60.0, 8), SetEntry(60.0, 6), SetEntry(60.0, 6), SetEntry(60.0, 6)), state.active!!.log.sets)
    }

    @Test fun `finishing a set starts the rest timer, undoing it stops it`() {
        val started = AppState().start("Push day", listOf("bench-press"), 0)
        val one = started.toggleSet(0, 1_000)
        assertEquals(1_000 + REST_MS, one.active!!.restEndsAt)
        assertEquals(1, one.active!!.nextSet)
        assertNull(one.toggleSet(0, 2_000).active!!.restEndsAt)
    }

    @Test fun `there is no rest after the last set`() {
        var state = AppState().start("Bench", listOf("bench-press"), 0)
        repeat(4) { state = state.toggleSet(it, 1_000) }
        assertNull(state.active!!.restEndsAt)
        assertEquals(true, state.active!!.allDone)
    }

    @Test fun `a new weight carries over to the sets still to do`() {
        val state = AppState().start("Bench", listOf("bench-press"), 0).toggleSet(0, 0).changeSet(1, 62.5, 5)
        assertEquals(listOf(40.0, 62.5, 62.5, 62.5), state.active!!.log.sets.map { it.kg })
    }

    @Test fun `finishing keeps done sets only, and an empty workout isn't saved`() {
        val started = AppState().start("Push day", listOf("bench-press", "dips"), 0)
        assertEquals(emptyList<Workout>(), started.finish(60_000).history)
        val done = started.toggleSet(0, 0).finish(20 * 60_000)
        assertNull(done.active)
        assertEquals(20, done.history.single().minutes)
        assertEquals(1, done.history.single().setsDone())
        assertEquals(listOf("bench-press"), done.history.single().logs.map { it.exerciseId })
    }

    @Test fun `everything survives saving and loading`() {
        val custom = Exercise("custom-1", "Sled push", Muscle.Legs, 20.0, "", custom = true)
        val state = sampleState(wednesday).copy(customExercises = listOf(custom)).start("Sled", listOf("custom-1"), 5).toggleSet(0, 10)
        assertEquals(state, readState(state.toJson().toString()))
        assertEquals(AppState(), readState(AppState().toJson().toString()))
    }

    @Test fun `every plan uses exercises that exist`() {
        Catalog.plans.flatMap { it.exercises }.forEach { id -> assertNotNull(id, AppState().exercise(id)) }
        assertEquals(Catalog.exercises.size, Catalog.exercises.map { it.id }.toSet().size)
    }

    @Test fun `sample data works on every day of the week`() {
        repeat(7) { i ->
            val today = wednesday.plusDays(i.toLong())
            val state = sampleState(today)
            assertEquals("Push day", state.nextPlan().name)
            assertEquals(true, state.weekStreak(today) >= 5)
            assertEquals(true, state.history.all { it.day() < today })
        }
    }
}
