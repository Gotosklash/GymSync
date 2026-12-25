package com.gymsync.app.data

enum class Muscle(val label: String) {
    Chest("Chest"), Back("Back"), Shoulders("Shoulders"), Biceps("Biceps"),
    Triceps("Triceps"), Legs("Legs"), Abs("Abs"), Forearms("Forearms"),
}

enum class Meal(val label: String) {
    Breakfast("Breakfast"), Lunch("Lunch"), Dinner("Dinner"), Snack("Snack"),
}

data class Exercise(
    val id: String,
    val name: String,
    val muscle: Muscle,
    val startKg: Double,
    val tip: String,
    val bodyweight: Boolean = false,
    val custom: Boolean = false,
)

data class Plan(val id: String, val name: String, val about: String, val minutes: Int, val exercises: List<String>)

data class SetEntry(val kg: Double, val reps: Int, val done: Boolean = false)

data class ExerciseLog(val exerciseId: String, val sets: List<SetEntry>)

/** A finished workout. [startedAt] is in epoch milliseconds. */
data class Workout(val name: String, val startedAt: Long, val minutes: Int, val logs: List<ExerciseLog>)

/** The workout being done right now. It is saved after every tap, so closing the app loses nothing. */
data class ActiveWorkout(
    val name: String,
    val startedAt: Long,
    val logs: List<ExerciseLog>,
    val current: Int = 0,
    val restEndsAt: Long? = null,
)

data class FoodEntry(
    val id: Long,
    val day: Long,
    val meal: Meal,
    val name: String,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
)

data class Goals(
    val workouts: Int = 3,
    val kcal: Int = 2200,
    val protein: Int = 150,
    val carbs: Int = 250,
    val fat: Int = 70,
)

data class AppState(
    val ready: Boolean = false,
    val name: String = "",
    val goals: Goals = Goals(),
    val history: List<Workout> = emptyList(),
    val active: ActiveWorkout? = null,
    val food: List<FoodEntry> = emptyList(),
    val customExercises: List<Exercise> = emptyList(),
) {
    val exercises: List<Exercise> get() = customExercises + Catalog.exercises
    fun exercise(id: String): Exercise? = exercises.find { it.id == id }
}
