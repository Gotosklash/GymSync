package com.gymsync.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeScreen(onStart: (name: String, workouts: Int) -> Unit, onSample: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var workouts by rememberSaveable { mutableIntStateOf(3) }
    Column(Modifier.fillMaxSize().imePadding().scrollableColumn().padding(Space.three)) {
        Box(Modifier.padding(top = Space.four).size(72.dp).clip(Corner.medium).background(Tone.green), Alignment.Center) {
            Icon(Icons.train, null, Modifier.size(40.dp), Tone.onGreen)
        }
        Text("GymSync", Modifier.padding(top = Space.three).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        Text("Your workouts, food and progress in one place.", Modifier.padding(top = Space.one), Tone.quiet, style = MaterialTheme.typography.bodyLarge)
        Field(name, { name = it }, "Your name", Modifier.fillMaxWidth().padding(top = Space.four))
        Stepper("Workouts a week", "$workouts", { workouts = (workouts - 1).coerceAtLeast(1) }, { workouts = (workouts + 1).coerceAtMost(7) }, Modifier.padding(vertical = Space.two))
        MainButton("Get started", { onStart(name.trim(), workouts) })
        SecondButton("Look around with sample data", onSample, Modifier.padding(top = Space.one))
    }
}
