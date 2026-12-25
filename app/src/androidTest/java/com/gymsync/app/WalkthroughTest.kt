package com.gymsync.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.gymsync.app.data.AppState
import com.gymsync.app.data.sampleState
import com.gymsync.app.ui.GymSyncTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/** Goes through the app the way a person would. */
class WalkthroughTest {
    @get:Rule val compose = createComposeRule()
    private var state by mutableStateOf(AppState())

    private fun open(from: AppState) {
        state = from
        compose.setContent { GymSyncTheme { GymSync(state) { state = state.it() } } }
    }

    private fun tap(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()
    private fun tapLabel(label: String) = compose.onNodeWithContentDescription(label).performClick()

    @Test fun firstWorkout() {
        open(AppState())
        compose.onNode(hasSetTextAction()).performTextInput("Hamdi")
        tap("Get started")
        compose.onNodeWithText("Hamdi", substring = true).assertExists()
        tap("Start workout")
        compose.onNodeWithText("Exercise 1 of 6").assertExists()
        tap("Finish set 1")
        compose.onNodeWithText("Rest").assertExists()
        tap("Skip rest")
        compose.onNodeWithText("Sets done").assertExists()
        repeat(3) { tap("Finish set ${it + 2}") }
        tap("Next exercise")
        compose.onNodeWithText("Exercise 2 of 6").assertExists()
        tapLabel("Workout options")
        tap("Finish workout")
        compose.onNodeWithText("Nice work").assertExists()
        tap("Done")
        compose.onNodeWithText("1 of 3 workouts").assertExists()
        assertEquals(4, state.history.single().logs.single().sets.size)
    }

    @Test fun changeWeightAndDiscard() {
        open(sampleState(LocalDate.now()))
        val before = state.history.size
        tap("Start workout")
        val kg = state.active!!.logs[0].sets[0].kg
        compose.onNode(SemanticsMatcher("Change set 1") { it.config.getOrNull(SemanticsActions.OnClick)?.label == "Change set 1" }).performClick()
        tapLabel("More: Weight")
        tap("Done")
        assertEquals(kg + 2.5, state.active!!.logs[0].sets[2].kg, 0.0)
        tapLabel("Workout options")
        tap("Discard workout")
        tap("Discard")
        assertNull(state.active)
        assertEquals(before, state.history.size)
    }

    @Test fun addAndRemoveFood() {
        open(AppState(ready = true))
        tap("Food")
        compose.onNode(hasText("Dinner") and hasClickAction()).performScrollTo().performClick()
        compose.onNode(hasText("What did you eat?") and hasSetTextAction()).performTextInput("Pasta")
        compose.onNode(hasText("Calories") and hasSetTextAction()).performTextInput("600")
        compose.onNodeWithText("Add to dinner").performScrollTo().performClick()
        compose.onNodeWithText("1,600").assertExists()
        compose.onNode(hasText("Dinner") and hasClickAction()).performScrollTo().performClick()
        tapLabel("Remove Pasta")
        assertEquals(0, state.food.size)
    }

    @Test fun findAndAddExercise() {
        open(AppState(ready = true))
        tap("Train")
        compose.onNode(hasSetTextAction()).performTextInput("Sled push")
        tap("Add an exercise")
        compose.onNode(hasText("Legs") and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
        tap("Add")
        assertEquals("Sled push", state.customExercises.single().name)
        compose.onAllNodesWithText("Sled push").onFirst().assertExists()
    }
}
