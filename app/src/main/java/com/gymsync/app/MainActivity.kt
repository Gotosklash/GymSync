package com.gymsync.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import com.gymsync.app.data.AppState
import com.gymsync.app.data.Goals
import com.gymsync.app.data.finish
import com.gymsync.app.data.sampleState
import com.gymsync.app.data.start
import com.gymsync.app.ui.*
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val model: GymViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bar = SystemBarStyle.dark(Tone.background.copy(alpha = 0f).toArgb())
        enableEdgeToEdge(bar, bar)
        setContent { GymSyncTheme { GymSync(model.state, model::update) } }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.home), Train("Train", Icons.train), Food("Food", Icons.food), You("You", Icons.person)
}

private enum class Page { Welcome, Tabs, Workout, Summary }

@Composable
fun GymSync(state: AppState, update: (AppState.() -> AppState) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }
    var training by rememberSaveable { mutableStateOf(false) }
    var summary by rememberSaveable { mutableStateOf(false) }
    val page = when {
        !state.ready -> Page.Welcome
        summary && state.history.isNotEmpty() -> Page.Summary
        training && state.active != null -> Page.Workout
        else -> Page.Tabs
    }
    fun start(name: String, exercises: List<String>) {
        update { start(name, exercises, System.currentTimeMillis()) }
        training = true
    }
    fun finish() {
        val before = state.history.size
        val next = state.finish(System.currentTimeMillis())
        update { next }
        training = false
        tab = Tab.Home
        summary = next.history.size > before
    }

    BackHandler(page == Page.Workout) { training = false }
    BackHandler(page == Page.Summary) { summary = false }
    BackHandler(page == Page.Tabs && tab != Tab.Home) { tab = Tab.Home }

    Surface(color = Tone.background) {
        AnimatedContent(page, transitionSpec = { (fadeIn() + slideInVertically { it / 16 }) togetherWith fadeOut() }, label = "page") { shown ->
            when (shown) {
                Page.Tabs -> Tabs(tab, { tab = it }) {
                    when (it) {
                        Tab.Home -> HomeScreen(state, { plan -> start(plan.name, plan.exercises) }, { training = true }, { tab = Tab.You })
                        Tab.Train -> TrainScreen(
                            state, { name, exercises -> if (state.active == null) start(name, exercises) else training = true },
                            { update { copy(customExercises = customExercises + it) } }, { update { copy(customExercises = customExercises - it) } },
                        )
                        Tab.Food -> FoodScreen(state, { update { copy(food = food + it) } }, { update { copy(food = food - it) } })
                        Tab.You -> YouScreen(state, update)
                    }
                }
                else -> Box(Modifier.safeDrawingPadding()) {
                    when (shown) {
                        Page.Workout -> WorkoutScreen(state, update, { training = false }, ::finish)
                        Page.Summary -> state.history.lastOrNull()?.let { SummaryScreen(it, state) { summary = false } }
                        else -> WelcomeScreen(
                            { name, workouts -> tab = Tab.Home; update { AppState(ready = true, name = name, goals = Goals(workouts = workouts)) } },
                            { tab = Tab.Home; update { sampleState(LocalDate.now()) } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Tabs(tab: Tab, onTab: (Tab) -> Unit, content: @Composable (Tab) -> Unit) =
    Scaffold(
        containerColor = Tone.background,
        bottomBar = {
            NavigationBar(containerColor = Tone.card) {
                Tab.entries.forEach {
                    NavigationBarItem(
                        it == tab, { onTab(it) }, { Icon(it.icon, null) }, label = { Text(it.label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(Tone.green, Tone.ink, Tone.greenDeep, Tone.quiet, Tone.quiet),
                    )
                }
            }
        },
    ) { inset ->
        AnimatedContent(tab, Modifier.padding(inset).consumeWindowInsets(inset), { fadeIn() togetherWith fadeOut() }, label = "tab") { content(it) }
    }
