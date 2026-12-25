package com.gymsync.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.gymsync.app.data.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

fun LocalDate.long(): String = format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))

@Composable
fun HomeScreen(state: AppState, onStart: (Plan) -> Unit, onContinue: () -> Unit, onProfile: () -> Unit) {
    val today = LocalDate.now()
    val hour = LocalTime.now().hour
    val hello = if (hour < 5) "Hi" else if (hour < 12) "Morning" else if (hour < 18) "Afternoon" else "Evening"
    Column(Modifier.fillMaxSize().scrollableColumn().padding(Space.three)) {
        PageHeader(today.long(), if (state.name.isBlank()) hello else "$hello, ${state.name}") {
            RoundButton(Icons.person, "Your page", onProfile, fill = Tone.greenDeep, ink = Tone.green)
        }
        Spacer(Modifier.height(Space.three))
        val plan = state.nextPlan()
        val active = state.active
        if (active != null) {
            Hero("In progress", active.name, "${count(active.logs.sumOf { l -> l.sets.count { it.done } }, "set")} done so far", "Continue", onContinue)
        } else {
            Hero("Next up, ${plan.minutes} min", plan.name, "${plan.exercises.size} exercises", "Start workout") { onStart(plan) }
        }

        Spacer(Modifier.height(Space.four))
        val done = state.workoutsThisWeek(today)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Title("This week")
            Quiet("$done of ${count(state.goals.workouts, "workout")}")
        }
        Spacer(Modifier.height(Space.two))
        Week(state.weekMinutes(today), today)

        Spacer(Modifier.height(Space.three))
        Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(Space.two)) {
            Stat("Streak", count(state.weekStreak(today), "week"), Modifier.weight(1f))
            Stat("Lifted this month", state.monthVolume(today).lifted(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun Hero(over: String, title: String, about: String, button: String, onClick: () -> Unit) =
    Column(
        Modifier.fillMaxWidth().clip(Corner.large).background(Tone.green).drawBehind {
            val centre = Offset(size.width - 72.dp.toPx(), 72.dp.toPx())
            listOf(32, 72, 112).forEach { drawCircle(Tone.onGreen.copy(alpha = 0.12f), it.dp.toPx(), centre, style = Stroke(20.dp.toPx())) }
        }.padding(Space.three),
    ) {
        Quiet(over, color = Tone.onGreenQuiet)
        Text(title, Modifier.padding(top = Space.half), Tone.onGreen, style = MaterialTheme.typography.headlineLarge)
        Quiet(about, Modifier.padding(top = Space.half), Tone.onGreenQuiet)
        Button(
            onClick, Modifier.padding(top = Space.three).heightIn(min = 56.dp), shape = Corner.pill,
            colors = ButtonDefaults.buttonColors(Tone.onGreen, Tone.ink), contentPadding = PaddingValues(start = 20.dp, end = Space.three),
        ) {
            Icon(Icons.play, null, Modifier.size(20.dp))
            Spacer(Modifier.width(Space.one))
            Text(button, style = MaterialTheme.typography.labelLarge)
        }
    }

@Composable
private fun Week(minutes: List<Int>, today: LocalDate) {
    val top = maxOf(60, minutes.max())
    val monday = today.minusDays(today.dayOfWeek.value - 1L)
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        minutes.forEachIndexed { i, value ->
            val day = monday.plusDays(i.toLong()).dayOfWeek
            val isToday = day == today.dayOfWeek
            Column(
                Modifier.clearAndSetSemantics { contentDescription = "${day.getDisplayName(TextStyle.FULL, Locale.getDefault())}, $value minutes" },
                Arrangement.spacedBy(Space.one), Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(32.dp, 80.dp).clip(Corner.pill).background(Tone.raised), Alignment.BottomCenter) {
                    if (value > 0) Box(Modifier.fillMaxWidth().fillMaxHeight((value / top.toFloat()).coerceAtLeast(0.4f)).clip(Corner.pill).background(if (isToday) Tone.green else Tone.greenSoft))
                }
                Text(day.getDisplayName(TextStyle.NARROW, Locale.getDefault()), color = if (isToday) Tone.ink else Tone.quiet, style = if (isToday) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall)
                Box(Modifier.size(4.dp).clip(CircleShape).background(if (isToday) Tone.green else Tone.background))
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) = Card(modifier.fillMaxHeight()) {
    Quiet(label)
    Text(value, Modifier.padding(top = Space.one), style = MaterialTheme.typography.headlineMedium)
}
