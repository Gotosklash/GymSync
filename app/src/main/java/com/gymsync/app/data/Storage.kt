package com.gymsync.app.data

import org.json.JSONArray
import org.json.JSONObject

private fun <T> List<T>.json(item: (T) -> JSONObject): JSONArray = JSONArray().also { a -> forEach { a.put(item(it)) } }
private fun <T> JSONArray?.read(item: (JSONObject) -> T): List<T> = if (this == null) emptyList() else List(length()) { item(getJSONObject(it)) }

private fun logJson(log: ExerciseLog) = JSONObject().put("exercise", log.exerciseId)
    .put("sets", log.sets.json { JSONObject().put("kg", it.kg).put("reps", it.reps).put("done", it.done) })

private fun readLog(o: JSONObject) = ExerciseLog(
    o.getString("exercise"),
    o.getJSONArray("sets").read { SetEntry(it.getDouble("kg"), it.getInt("reps"), it.getBoolean("done")) },
)

fun AppState.toJson(): JSONObject = JSONObject()
    .put("ready", ready)
    .put("name", name)
    .put("goals", JSONObject().put("workouts", goals.workouts).put("kcal", goals.kcal).put("protein", goals.protein).put("carbs", goals.carbs).put("fat", goals.fat))
    .put("history", history.json { JSONObject().put("name", it.name).put("startedAt", it.startedAt).put("minutes", it.minutes).put("logs", it.logs.json(::logJson)) })
    .put("active", active?.let { JSONObject().put("name", it.name).put("startedAt", it.startedAt).put("current", it.current).put("restEndsAt", it.restEndsAt ?: 0L).put("logs", it.logs.json(::logJson)) })
    .put("food", food.json {
        JSONObject().put("id", it.id).put("day", it.day).put("meal", it.meal.name).put("name", it.name)
            .put("kcal", it.kcal).put("protein", it.protein).put("carbs", it.carbs).put("fat", it.fat)
    })
    .put("customExercises", customExercises.json {
        JSONObject().put("id", it.id).put("name", it.name).put("muscle", it.muscle.name).put("startKg", it.startKg).put("bodyweight", it.bodyweight)
    })

fun readState(text: String): AppState {
    val o = JSONObject(text)
    val g = o.getJSONObject("goals")
    return AppState(
        ready = o.getBoolean("ready"),
        name = o.getString("name"),
        goals = Goals(g.getInt("workouts"), g.getInt("kcal"), g.getInt("protein"), g.getInt("carbs"), g.getInt("fat")),
        history = o.optJSONArray("history").read { Workout(it.getString("name"), it.getLong("startedAt"), it.getInt("minutes"), it.getJSONArray("logs").read(::readLog)) },
        active = o.optJSONObject("active")?.let { a ->
            ActiveWorkout(a.getString("name"), a.getLong("startedAt"), a.getJSONArray("logs").read(::readLog), a.getInt("current"), a.getLong("restEndsAt").takeIf { it > 0 })
        },
        food = o.optJSONArray("food").read {
            FoodEntry(it.getLong("id"), it.getLong("day"), Meal.valueOf(it.getString("meal")), it.getString("name"), it.getInt("kcal"), it.getInt("protein"), it.getInt("carbs"), it.getInt("fat"))
        },
        customExercises = o.optJSONArray("customExercises").read {
            Exercise(it.getString("id"), it.getString("name"), Muscle.valueOf(it.getString("muscle")), it.getDouble("startKg"), "", it.getBoolean("bodyweight"), custom = true)
        },
    )
}
