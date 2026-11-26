package com.example.alexeduapp.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException

class ReadingViewModel(private val repository: ReadingRepository) : ViewModel() {
    private val current = MutableStateFlow<State>(State.Ready)
    val state = current.asStateFlow()

    fun load() {
        if (current.value == State.Loading || current.value is State.Loaded) return
        current.value = State.Loading
        viewModelScope.launch {
            current.value = try {
                State.Loaded(repository.fetchIntroduction())
            } catch (_: IOException) {
                State.Unavailable
            } catch (_: JSONException) {
                State.Unavailable
            }
        }
    }

    sealed interface State {
        data object Ready : State
        data object Loading : State
        data object Unavailable : State
        data class Loaded(val extract: String) : State
    }
}
