package com.gymsync.app

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.gymsync.app.data.AppState
import com.gymsync.app.data.readState
import com.gymsync.app.data.toJson

/** Holds everything the app knows and saves it on the phone after each change. */
class GymViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("gymsync", Context.MODE_PRIVATE)

    var state by mutableStateOf(prefs.getString("state", null)?.let { runCatching { readState(it) }.getOrNull() } ?: AppState())
        private set

    fun update(change: AppState.() -> AppState) {
        state = state.change()
        prefs.edit().putString("state", state.toJson().toString()).apply()
    }
}
