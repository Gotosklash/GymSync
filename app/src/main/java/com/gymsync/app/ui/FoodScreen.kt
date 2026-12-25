package com.gymsync.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gymsync.app.data.*
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

private val Meal.icon get() = when (this) {
    Meal.Breakfast -> Icons.sun
    Meal.Lunch -> Icons.bowl
    Meal.Dinner -> Icons.moon
    Meal.Snack -> Icons.apple
}

private fun mealNow(): Meal = when (LocalTime.now().hour) {
    in 4..10 -> Meal.Breakfast
    in 11..14 -> Meal.Lunch
    in 17..21 -> Meal.Dinner
    else -> Meal.Snack
}

@Composable
fun FoodScreen(state: AppState, onAdd: (FoodEntry) -> Unit, onRemove: (FoodEntry) -> Unit) {
    val today = LocalDate.now()
    val food = state.foodOn(today)
    val goals = state.goals
    var open by rememberSaveable { mutableStateOf<Meal?>(null) }
    val eaten = food.sumOf { it.kcal }
    val left = goals.kcal - eaten

    Column(Modifier.fillMaxSize().scrollableColumn().padding(Space.three)) {
        PageHeader(today.long(), "Food") { RoundButton(Icons.plus, "Add food", { open = mealNow() }, fill = Tone.green, ink = Tone.onGreen) }
        Card(Modifier.padding(top = Space.three).fillMaxWidth(), Space.three) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Quiet(if (left >= 0) "Left today" else "Over today")
                    Text(abs(left).grouped(), Modifier.padding(top = Space.half), style = MaterialTheme.typography.displayMedium)
                    Quiet("${eaten.grouped()} of ${goals.kcal.grouped()} kcal")
                }
                Ring(eaten / goals.kcal.toFloat(), 112.dp, 12.dp)
            }
            Spacer(Modifier.height(Space.one))
            Macro("Protein", food.sumOf { it.protein }, goals.protein, Tone.green)
            Macro("Carbs", food.sumOf { it.carbs }, goals.carbs, Tone.blue)
            Macro("Fat", food.sumOf { it.fat }, goals.fat, Tone.amber)
        }
        Title("Meals", Modifier.padding(top = Space.four, bottom = Space.one))
        Meal.entries.forEach { meal ->
            val items = food.filter { it.meal == meal }
            ListRow(meal.icon, meal.label, items.joinToString(", ") { it.name }.ifEmpty { "Nothing yet" }, { open = meal }) {
                if (items.isEmpty()) Icon(Icons.plus, null, tint = Tone.quiet) else Text(items.sumOf { it.kcal }.grouped(), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    open?.let { meal -> MealSheet(meal, food.filter { it.meal == meal }, { open = null }, { open = it }, onAdd, onRemove) }
}

@Composable
private fun Macro(label: String, value: Int, goal: Int, color: androidx.compose.ui.graphics.Color) =
    Column(Modifier.padding(top = Space.two).semantics(mergeDescendants = true) {}) {
        Row(Modifier.fillMaxWidth().padding(bottom = Space.one), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Quiet("$value of $goal g")
        }
        Bar(value / goal.toFloat(), color)
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealSheet(meal: Meal, items: List<FoodEntry>, onClose: () -> Unit, onMeal: (Meal) -> Unit, onAdd: (FoodEntry) -> Unit, onRemove: (FoodEntry) -> Unit) = Sheet(onClose) {
    var name by rememberSaveable { mutableStateOf("") }
    var kcal by rememberSaveable { mutableStateOf("") }
    var protein by rememberSaveable { mutableStateOf("") }
    var carbs by rememberSaveable { mutableStateOf("") }
    var fat by rememberSaveable { mutableStateOf("") }
    Title("Add food")
    FlowRow(Modifier.padding(top = Space.one), Arrangement.spacedBy(Space.one)) { Meal.entries.forEach { m -> Choice(m.label, m == meal) { onMeal(m) } } }
    items.forEach { item ->
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Quiet("${item.kcal.grouped()} kcal")
            }
            RoundButton(Icons.close, "Remove ${item.name}", { onRemove(item) }, fill = Tone.card, ink = Tone.quiet)
        }
    }
    Field(name, { name = it }, "What did you eat?", Modifier.fillMaxWidth().padding(top = Space.one))
    Field(kcal, { kcal = it }, "Calories", Modifier.fillMaxWidth().padding(top = Space.one), number = true)
    // Three in a row, or one under another when the phone's text is set large.
    @Composable fun grams(modifier: Modifier) {
        Field(protein, { protein = it }, "Protein", modifier, number = true)
        Field(carbs, { carbs = it }, "Carbs", modifier, number = true)
        Field(fat, { fat = it }, "Fat", modifier, number = true)
    }
    if (LocalDensity.current.fontScale > 1.2f) Column(Modifier.padding(vertical = Space.one), Arrangement.spacedBy(Space.one)) { grams(Modifier.fillMaxWidth()) }
    else Row(Modifier.padding(vertical = Space.one), Arrangement.spacedBy(Space.one)) { grams(Modifier.weight(1f)) }
    Quiet("Protein, carbs and fat are in grams. You can leave them empty.", Modifier.padding(bottom = Space.two))
    MainButton("Add to ${meal.label.lowercase()}", {
        fun number(text: String) = text.toIntOrNull() ?: 0
        onAdd(FoodEntry(System.currentTimeMillis(), LocalDate.now().toEpochDay(), meal, name.trim(), number(kcal), number(protein), number(carbs), number(fat)))
        onClose()
    }, enabled = name.isNotBlank() && kcal.isNotBlank())
}
