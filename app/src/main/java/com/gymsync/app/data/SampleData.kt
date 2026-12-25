package com.gymsync.app.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/** Made-up workouts and meals, so you can look around before adding your own. */
fun sampleState(today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): AppState {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val days = (5L downTo 0L).flatMap { w -> listOf(0L, 2L, 4L).map { monday.minusWeeks(w).plusDays(it) } }.filter { it < today }
    val history = days.mapIndexed { i, day ->
        val plan = Catalog.plans[(i + Catalog.plans.size - days.size % Catalog.plans.size) % Catalog.plans.size]
        val logs = plan.exercises.map { id ->
            val exercise = Catalog.exercises.first { it.id == id }
            val kg = if (exercise.bodyweight) 0.0 else exercise.startKg + (i / 4) * 2.5
            ExerciseLog(id, listOf(8, 8, 7).map { SetEntry(kg, it, done = true) })
        }
        Workout(plan.name, day.atTime(18, 10).atZone(zone).toInstant().toEpochMilli(), plan.minutes + (i * 7) % 11 - 4, logs)
    }
    val day = today.toEpochDay()
    return AppState(
        ready = true,
        name = "Sam",
        history = history,
        food = listOf(
            FoodEntry(1, day, Meal.Breakfast, "Oats and yogurt", 340, 22, 48, 7),
            FoodEntry(2, day, Meal.Breakfast, "Banana", 105, 1, 27, 0),
            FoodEntry(3, day, Meal.Lunch, "Chicken rice bowl", 640, 48, 72, 16),
            FoodEntry(4, day, Meal.Snack, "Protein shake", 180, 27, 8, 3),
        ),
    )
}
