package com.gymsync.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.gymsync.app.data.*

@Composable
fun TrainScreen(state: AppState, onStart: (String, List<String>) -> Unit, onAdd: (Exercise) -> Unit, onRemove: (Exercise) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var muscle by rememberSaveable { mutableStateOf<Muscle?>(null) }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val found = state.exercises.filter { (muscle == null || it.muscle == muscle) && it.name.contains(query.trim(), ignoreCase = true) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = Space.three)) {
        item {
            Box(Modifier.padding(horizontal = Space.three)) {
                PageHeader("Pick a plan or one exercise", "Train") { RoundButton(Icons.plus, "Add your own exercise", { adding = true }, fill = Tone.green, ink = Tone.onGreen) }
            }
            Row(
                Modifier.padding(top = Space.three).horizontalScroll(rememberScrollState()).padding(horizontal = Space.three).height(IntrinsicSize.Max),
                Arrangement.spacedBy(Space.two),
            ) { Catalog.plans.forEach { PlanCard(it) { onStart(it.name, it.exercises) } } }
            Title("Exercises", Modifier.padding(start = Space.three, top = Space.four))
            Field(query, { query = it }, "Search", Modifier.fillMaxWidth().padding(start = Space.three, end = Space.three, top = Space.one), icon = Icons.search)
            Row(Modifier.padding(vertical = Space.one).horizontalScroll(rememberScrollState()).padding(horizontal = Space.three), Arrangement.spacedBy(Space.one)) {
                Choice("All", muscle == null) { muscle = null }
                Muscle.entries.forEach { m -> Choice(m.label, muscle == m) { muscle = if (muscle == m) null else m } }
            }
        }
        items(found, key = { it.id }) { exercise ->
            val best = state.bestSet(exercise.id)
            ListRow(Icons.train, exercise.name, exercise.muscle.label, { open = exercise.id }, Modifier.animateItem().padding(horizontal = Space.three)) {
                if (best != null) Text(if (best.kg > 0) "${best.kg.kg()} kg" else "${best.reps} reps", style = MaterialTheme.typography.titleSmall)
            }
        }
        if (found.isEmpty()) item {
            Column(Modifier.padding(Space.three)) {
                Text("Nothing found. You can add it yourself.", color = Tone.quiet, style = MaterialTheme.typography.bodyLarge)
                SecondButton("Add an exercise", { adding = true }, Modifier.padding(top = Space.two))
            }
        }
    }

    open?.let { id ->
        val exercise = state.exercise(id)
        if (exercise == null) open = null else Sheet({ open = null }) {
            Quiet(exercise.muscle.label)
            Text(exercise.name, Modifier.padding(top = Space.half), style = MaterialTheme.typography.headlineMedium)
            if (exercise.tip.isNotBlank()) Text(exercise.tip, Modifier.padding(top = Space.two), style = MaterialTheme.typography.bodyLarge)
            val best = state.bestSet(id)
            val last = state.lastSets(id).lastOrNull()
            if (best != null && last != null) Row(Modifier.padding(top = Space.three), Arrangement.spacedBy(Space.two)) {
                listOf("Best set" to best, "Last time" to last).forEach { (label, set) ->
                    Column(Modifier.weight(1f).clip(Corner.medium).background(Tone.raised).padding(Space.two)) {
                        Quiet(label)
                        Text(set.text(exercise.bodyweight), Modifier.padding(top = Space.half), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            Spacer(Modifier.height(Space.three))
            if (state.active == null) MainButton("Start with this", { open = null; onStart(exercise.name, listOf(id)) })
            else Quiet("You have a workout in progress. Finish it before you start another.")
            if (exercise.custom && state.active?.logs?.any { it.exerciseId == id } != true)
                SecondButton("Remove exercise", { open = null; onRemove(exercise) }, Modifier.padding(top = Space.one), Tone.red)
        }
    }
    if (adding) AddExercise(query, { adding = false }) { onAdd(it); query = ""; muscle = null; adding = false }
}

@Composable
private fun PlanCard(plan: Plan, onClick: () -> Unit) =
    Column(
        Modifier.width(androidx.compose.ui.unit.Dp(200f)).fillMaxHeight().clip(Corner.medium).background(Tone.card)
            .clickable(onClickLabel = "Start ${plan.name}", role = Role.Button, onClick = onClick).padding(Space.two),
        Arrangement.SpaceBetween,
    ) {
        Column {
            Title(plan.name)
            Quiet(plan.about, Modifier.padding(top = Space.half))
        }
        Row(Modifier.fillMaxWidth().padding(top = Space.three), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Quiet("${plan.exercises.size} exercises, ${plan.minutes} min", Modifier.weight(1f))
            Icon(Icons.play, null, tint = Tone.green)
        }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExercise(suggested: String, onClose: () -> Unit, onAdd: (Exercise) -> Unit) = Sheet(onClose) {
    var name by rememberSaveable { mutableStateOf(suggested) }
    var muscle by rememberSaveable { mutableStateOf(Muscle.Chest) }
    var bodyweight by rememberSaveable { mutableStateOf(false) }
    Title("Add an exercise")
    Field(name, { name = it }, "Name", Modifier.fillMaxWidth().padding(top = Space.two))
    FlowRow(Modifier.padding(top = Space.two), Arrangement.spacedBy(Space.one)) { Muscle.entries.forEach { m -> Choice(m.label, m == muscle) { muscle = m } } }
    Row(
        Modifier.fillMaxWidth().padding(vertical = Space.one).heightIn(min = Space.touch).clip(Corner.small)
            .clickable(role = Role.Switch) { bodyweight = !bodyweight }.semantics(mergeDescendants = true) {},
        Arrangement.SpaceBetween, Alignment.CenterVertically,
    ) {
        Text("Uses only body weight", style = MaterialTheme.typography.bodyLarge)
        Switch(bodyweight, null)
    }
    MainButton("Add", {
        onAdd(Exercise("custom-${System.currentTimeMillis()}", name.trim(), muscle, if (bodyweight) 0.0 else 10.0, "", bodyweight, custom = true))
    }, enabled = name.isNotBlank())
}
