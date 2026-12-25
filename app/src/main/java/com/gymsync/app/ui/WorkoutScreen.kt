package com.gymsync.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gymsync.app.data.*
import kotlinx.coroutines.delay

fun SetEntry.text(bodyweight: Boolean): String = if (bodyweight && kg == 0.0) "$reps reps" else "${kg.kg()} kg for $reps"

@Composable
fun WorkoutScreen(state: AppState, update: (AppState.() -> AppState) -> Unit, onClose: () -> Unit, onFinish: () -> Unit) {
    val active = state.active ?: return
    val exercise = state.exercise(active.log.exerciseId)
    val bodyweight = exercise?.bodyweight == true
    var editing by rememberSaveable { mutableStateOf<Int?>(null) }
    var menu by remember { mutableStateOf(false) }
    var discarding by rememberSaveable { mutableStateOf(false) }
    val done = active.log.sets.count { it.done }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.three, vertical = Space.one), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            RoundButton(Icons.back, "Back to home", onClose)
            Text("Exercise ${active.current + 1} of ${active.logs.size}", color = Tone.quiet, style = MaterialTheme.typography.bodyMedium)
            Box {
                RoundButton(Icons.more, "Workout options", { menu = true })
                DropdownMenu(menu, { menu = false }, shape = Corner.small, containerColor = Tone.raised) {
                    @Composable fun item(text: String, enabled: Boolean = true, action: () -> Unit) =
                        DropdownMenuItem({ Text(text, style = MaterialTheme.typography.bodyLarge) }, { menu = false; action() }, enabled = enabled)
                    item("Previous exercise", active.current > 0) { update { goToExercise(active.current - 1) } }
                    item("Next exercise", active.current < active.logs.lastIndex) { update { goToExercise(active.current + 1) } }
                    item("Add a set") { update { addSet() } }
                    item("Finish workout") { onFinish() }
                    item("Discard workout") { discarding = true }
                }
            }
        }
        Column(Modifier.weight(1f).scrollableColumn().padding(horizontal = Space.three, vertical = Space.two)) {
            Text(exercise?.name ?: "Exercise", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
            val last = state.lastSets(active.log.exerciseId)
            Text(
                if (last.isEmpty()) exercise?.tip?.ifBlank { null } ?: "First time doing this one"
                else "Last time: ${if (bodyweight) "" else "${last.last().kg.kg()} kg for "}${last.joinToString(", ") { it.reps.toString() }}${if (bodyweight) " reps" else ""}",
                Modifier.padding(top = Space.half), Tone.quiet, style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(Space.three))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Rest(active.restEndsAt, done, active.log.sets.size, update)
            }
            Spacer(Modifier.height(Space.three))
            Column(verticalArrangement = Arrangement.spacedBy(Space.one)) {
                active.log.sets.forEachIndexed { i, set ->
                    SetRow(i + 1, set, bodyweight, i == active.nextSet, { editing = i }) { update { toggleSet(i, System.currentTimeMillis()) } }
                }
            }
        }
        Box(Modifier.padding(start = Space.three, end = Space.three, top = Space.one, bottom = Space.two)) {
            when {
                active.nextSet >= 0 -> MainButton("Finish set ${active.nextSet + 1}", { update { toggleSet(active.nextSet, System.currentTimeMillis()) } })
                active.allDone || active.current == active.logs.lastIndex -> MainButton("Finish workout", onFinish)
                else -> MainButton("Next exercise", { update { goToExercise(active.current + 1) } })
            }
        }
    }

    editing?.let { i ->
        val set = active.log.sets.getOrNull(i)
        if (set == null) editing = null else Sheet({ editing = null }) {
            Title("Set ${i + 1}")
            Spacer(Modifier.height(Space.two))
            Stepper(if (bodyweight) "Added weight" else "Weight", "${set.kg.kg()} kg", { update { changeSet(i, set.kg - 2.5, set.reps) } }, { update { changeSet(i, set.kg + 2.5, set.reps) } })
            Stepper("Reps", "${set.reps}", { update { changeSet(i, set.kg, set.reps - 1) } }, { update { changeSet(i, set.kg, set.reps + 1) } })
            Quiet("Sets you haven't done yet change with it.", Modifier.padding(vertical = Space.two))
            MainButton("Done", { editing = null })
        }
    }
    if (discarding) AlertDialog(
        onDismissRequest = { discarding = false },
        title = { Text("Discard this workout?", style = MaterialTheme.typography.titleLarge) },
        text = { Text("The sets you finished won't be saved.") },
        confirmButton = { TextButton({ discarding = false; update { copy(active = null) }; onClose() }) { Text("Discard", color = Tone.red) } },
        dismissButton = { TextButton({ discarding = false }) { Text("Keep going") } },
        containerColor = Tone.card,
    )
}

/** The ring counts down while you rest, and shows how many sets are done the rest of the time. */
@Composable
private fun Rest(endsAt: Long?, done: Int, total: Int, update: (AppState.() -> AppState) -> Unit) {
    val haptics = LocalHapticFeedback.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endsAt) {
        while (endsAt != null) {
            now = System.currentTimeMillis()
            if (now >= endsAt) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                update { skipRest() }
                break
            }
            delay(200)
        }
    }
    val left = ((endsAt ?: 0L) - now).coerceAtLeast(0L)
    val resting = endsAt != null && left > 0
    val seconds = ((left + 999) / 1000).toInt()
    Ring(if (resting) left / REST_MS.toFloat() else done / total.toFloat(), 192.dp, 14.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Quiet(if (resting) "Rest" else "Sets done")
            Text(if (resting) "%d:%02d".format(seconds / 60, seconds % 60) else "$done", style = MaterialTheme.typography.displayMedium)
            Quiet(if (resting) "then set ${done + 1}" else "of $total")
        }
    }
    Row(Modifier.padding(top = Space.one).height(Space.touch), Arrangement.spacedBy(Space.one)) {
        if (resting) {
            TextButton({ update { addRest(15_000) } }) { Text("Add 15 s", style = MaterialTheme.typography.titleSmall) }
            TextButton({ update { skipRest() } }) { Text("Skip rest", style = MaterialTheme.typography.titleSmall) }
        }
    }
}

@Composable
private fun SetRow(number: Int, set: SetEntry, bodyweight: Boolean, current: Boolean, onEdit: () -> Unit, onToggle: () -> Unit) =
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(Corner.medium)
            .background(if (current) Tone.greenDeep else Tone.card)
            .then(if (current) Modifier.border(2.dp, Tone.green, Corner.medium) else Modifier)
            .clickable(onClickLabel = "Change set $number", role = Role.Button, onClick = onEdit)
            .padding(start = Space.three, end = Space.one),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$number", Modifier.width(32.dp), Tone.quiet, style = MaterialTheme.typography.titleMedium)
        Amount(if (bodyweight && set.kg == 0.0) "Body" else set.kg.kg(), if (bodyweight && set.kg == 0.0) "weight" else "kg", Modifier.weight(1.2f))
        Amount("${set.reps}", "reps", Modifier.weight(1f))
        IconToggleButton(set.done, { onToggle() }, Modifier.size(Space.touch).semantics { contentDescription = "Set $number done" }) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).then(if (set.done) Modifier.background(Tone.green) else Modifier.border(2.dp, if (current) Tone.greenSoft else Tone.line, CircleShape)),
                Alignment.Center,
            ) { if (set.done) Icon(Icons.check, null, Modifier.size(18.dp), Tone.onGreen) }
        }
    }

@Composable
private fun Amount(value: String, unit: String, modifier: Modifier) = Row(modifier, Arrangement.spacedBy(Space.half)) {
    Text(value, Modifier.alignByBaseline(), style = MaterialTheme.typography.titleMedium)
    Quiet(unit, Modifier.alignByBaseline())
}

@Composable
fun SummaryScreen(workout: Workout, state: AppState, onDone: () -> Unit) =
    Column(Modifier.fillMaxSize().scrollableColumn().padding(Space.three), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(Space.four))
        Ring(1f, 112.dp, 12.dp) { Icon(Icons.check, null, Modifier.size(40.dp), Tone.green) }
        Text("Nice work", Modifier.padding(top = Space.three).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        Text("${workout.name} is saved.", Modifier.padding(top = Space.half), Tone.quiet, style = MaterialTheme.typography.bodyLarge)
        Card(Modifier.padding(vertical = Space.four).fillMaxWidth(), Space.three) {
            listOf("Time" to "${workout.minutes} min", "Sets" to "${workout.setsDone()}", "Lifted" to workout.volume().lifted()).forEach { (label, value) ->
                Row(Modifier.fillMaxWidth().heightIn(min = Space.touch), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(label, color = Tone.quiet, style = MaterialTheme.typography.bodyLarge)
                    Text(value, style = MaterialTheme.typography.titleLarge)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = Space.one), color = Tone.raised)
            workout.logs.forEach { log ->
                Row(Modifier.fillMaxWidth().padding(vertical = Space.one), Arrangement.SpaceBetween) {
                    Text(state.exercise(log.exerciseId)?.name ?: "Exercise", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Quiet(count(log.sets.size, "set"))
                }
            }
        }
        MainButton("Done", onDone)
    }
