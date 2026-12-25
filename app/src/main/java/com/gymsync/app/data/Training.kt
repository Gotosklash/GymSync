package com.gymsync.app.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

const val REST_MS = 90_000L
private const val SETS = 4
private const val REPS = 8

fun Workout.day(zone: ZoneId = ZoneId.systemDefault()): LocalDate = Instant.ofEpochMilli(startedAt).atZone(zone).toLocalDate()

/** Weight times reps, for the sets that were finished. */
fun Workout.volume(): Double = logs.sumOf { log -> log.sets.filter { it.done }.sumOf { it.kg * it.reps } }

fun Workout.setsDone(): Int = logs.sumOf { log -> log.sets.count { it.done } }

private fun LocalDate.monday(): LocalDate = with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** Minutes trained on each day of this week, Monday first. */
fun AppState.weekMinutes(today: LocalDate): List<Int> {
    val monday = today.monday()
    return List(7) { i -> history.filter { it.day() == monday.plusDays(i.toLong()) }.sumOf { it.minutes } }
}

fun AppState.workoutsThisWeek(today: LocalDate): Int = history.count { it.day().monday() == today.monday() }

/** Weeks in a row with a workout. This week only counts once it has one, but it doesn't break the streak. */
fun AppState.weekStreak(today: LocalDate): Int {
    val weeks = history.map { it.day().monday() }.toSet()
    var week = today.monday()
    if (week !in weeks) week = week.minusWeeks(1)
    var count = 0
    while (week in weeks) {
        count++
        week = week.minusWeeks(1)
    }
    return count
}

fun AppState.monthVolume(today: LocalDate): Double =
    history.filter { it.day().year == today.year && it.day().month == today.month }.sumOf { it.volume() }

/** The plan after the last one you finished. */
fun AppState.nextPlan(): Plan {
    val last = history.sortedByDescending { it.startedAt }.firstNotNullOfOrNull { w -> Catalog.plans.indexOfFirst { it.name == w.name }.takeIf { it >= 0 } }
    return Catalog.plans[((last ?: -1) + 1) % Catalog.plans.size]
}

fun AppState.lastSets(exerciseId: String): List<SetEntry> =
    history.sortedByDescending { it.startedAt }
        .firstNotNullOfOrNull { w -> w.logs.find { it.exerciseId == exerciseId }?.sets?.filter { it.done }?.ifEmpty { null } }
        .orEmpty()

fun AppState.bestSet(exerciseId: String): SetEntry? =
    history.flatMap { it.logs }.filter { it.exerciseId == exerciseId }.flatMap { it.sets }.filter { it.done }
        .maxWithOrNull(compareBy({ it.kg }, { it.reps }))

private fun AppState.freshLog(exerciseId: String): ExerciseLog {
    val last = lastSets(exerciseId)
    val fallback = SetEntry(last.lastOrNull()?.kg ?: exercise(exerciseId)?.startKg ?: 0.0, last.lastOrNull()?.reps ?: REPS)
    return ExerciseLog(exerciseId, List(maxOf(SETS, last.size)) { i -> (last.getOrNull(i) ?: fallback).copy(done = false) })
}

fun AppState.start(name: String, exercises: List<String>, now: Long): AppState =
    if (active != null || exercises.isEmpty()) this else copy(active = ActiveWorkout(name, now, exercises.map(::freshLog)))

private fun AppState.edit(change: ActiveWorkout.() -> ActiveWorkout): AppState = copy(active = active?.change())

private fun ActiveWorkout.editSets(change: (List<SetEntry>) -> List<SetEntry>): ActiveWorkout =
    copy(logs = logs.mapIndexed { i, log -> if (i == current) log.copy(sets = change(log.sets)) else log })

val ActiveWorkout.log: ExerciseLog get() = logs[current]
val ActiveWorkout.nextSet: Int get() = log.sets.indexOfFirst { !it.done }
val ActiveWorkout.allDone: Boolean get() = logs.all { log -> log.sets.all { it.done } }

fun AppState.toggleSet(index: Int, now: Long): AppState = edit {
    val finishing = log.sets.getOrNull(index)?.done == false
    val next = editSets { sets -> sets.mapIndexed { i, s -> if (i == index) s.copy(done = !s.done) else s } }
    next.copy(restEndsAt = if (finishing && !next.allDone) now + REST_MS else null)
}

/** Changes a set, and the unfinished ones after it, so you only type a new weight once. */
fun AppState.changeSet(index: Int, kg: Double, reps: Int): AppState = edit {
    editSets { sets -> sets.mapIndexed { i, s -> if (i == index || (i > index && !s.done)) s.copy(kg = kg.coerceIn(0.0, 999.0), reps = reps.coerceIn(1, 999)) else s } }
}

fun AppState.addSet(): AppState = edit { editSets { sets -> sets + (sets.lastOrNull() ?: SetEntry(0.0, REPS)).copy(done = false) } }

fun AppState.goToExercise(index: Int): AppState = edit { copy(current = index.coerceIn(logs.indices)) }

fun AppState.addRest(ms: Long): AppState = edit { copy(restEndsAt = restEndsAt?.plus(ms)) }

fun AppState.skipRest(): AppState = edit { copy(restEndsAt = null) }

/** Saves the finished sets. A workout with none isn't saved. */
fun AppState.finish(now: Long): AppState {
    val workout = active ?: return this
    val logs = workout.logs.map { log -> log.copy(sets = log.sets.filter { it.done }) }.filter { it.sets.isNotEmpty() }
    if (logs.isEmpty()) return copy(active = null)
    val minutes = ((now - workout.startedAt) / 60_000).toInt().coerceAtLeast(1)
    return copy(active = null, history = history + Workout(workout.name, workout.startedAt, minutes, logs))
}

fun AppState.foodOn(day: LocalDate): List<FoodEntry> = food.filter { it.day == day.toEpochDay() }
