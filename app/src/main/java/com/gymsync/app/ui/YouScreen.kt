package com.gymsync.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gymsync.app.data.*
import java.time.format.DateTimeFormatter

@Composable
fun YouScreen(state: AppState, update: (AppState.() -> AppState) -> Unit) {
    var clearing by rememberSaveable { mutableStateOf(false) }
    val goals = state.goals
    fun goal(change: Goals.() -> Goals) = update { copy(goals = goals.change()) }

    Column(Modifier.fillMaxSize().scrollableColumn().padding(Space.three)) {
        PageHeader(if (state.history.isEmpty()) "No workouts yet" else "${count(state.history.size, "workout")} so far", state.name.ifBlank { "You" })
        Field(state.name, { update { copy(name = it) } }, "Your name", Modifier.fillMaxWidth().padding(top = Space.three))

        Title("Goals", Modifier.padding(top = Space.four, bottom = Space.one))
        Stepper("Workouts a week", "${goals.workouts}", { goal { copy(workouts = (workouts - 1).coerceAtLeast(1)) } }, { goal { copy(workouts = (workouts + 1).coerceAtMost(7)) } })
        Stepper("Calories a day", goals.kcal.grouped(), { goal { copy(kcal = (kcal - 50).coerceAtLeast(1000)) } }, { goal { copy(kcal = (kcal + 50).coerceAtMost(6000)) } })
        Stepper("Protein", "${goals.protein} g", { goal { copy(protein = (protein - 5).coerceAtLeast(5)) } }, { goal { copy(protein = (protein + 5).coerceAtMost(500)) } })
        Stepper("Carbs", "${goals.carbs} g", { goal { copy(carbs = (carbs - 10).coerceAtLeast(10)) } }, { goal { copy(carbs = (carbs + 10).coerceAtMost(900)) } })
        Stepper("Fat", "${goals.fat} g", { goal { copy(fat = (fat - 5).coerceAtLeast(5)) } }, { goal { copy(fat = (fat + 5).coerceAtMost(300)) } })

        if (state.history.isNotEmpty()) {
            Title("Recent workouts", Modifier.padding(top = Space.four, bottom = Space.one))
            state.history.sortedByDescending { it.startedAt }.take(8).forEach { workout ->
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(workout.name, style = MaterialTheme.typography.titleMedium)
                        Quiet("${workout.day().format(DateTimeFormatter.ofPattern("EEE, MMM d"))}, ${workout.minutes} min")
                    }
                    Text(workout.volume().lifted(), style = MaterialTheme.typography.titleSmall)
                }
            }
        }
        SecondButton("Clear everything", { clearing = true }, Modifier.padding(top = Space.four), Tone.red)
        Quiet("Everything stays on this phone.", Modifier.padding(top = Space.two))
    }
    if (clearing) AlertDialog(
        onDismissRequest = { clearing = false },
        title = { Text("Clear everything?", style = MaterialTheme.typography.titleLarge) },
        text = { Text("This deletes your workouts, food and goals from this phone. You can't undo it.") },
        confirmButton = { TextButton({ clearing = false; update { AppState() } }) { Text("Clear", color = Tone.red) } },
        dismissButton = { TextButton({ clearing = false }) { Text("Keep") } },
        containerColor = Tone.card,
    )
}
