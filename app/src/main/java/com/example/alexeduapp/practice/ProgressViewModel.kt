package com.example.alexeduapp.practice

import android.database.SQLException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProgressViewModel(private val repository: PracticeRepository) : ViewModel() {
    val attempts = repository.attempts

    private val operation = MutableStateFlow(Operation.IDLE)
    val status = operation.asStateFlow()

    fun save(id: String, difficulty: Difficulty, correct: Int) {
        if (operation.value == Operation.DONE) return
        runOperation { repository.record(id, difficulty, correct) }
    }

    fun delete(id: String) = runOperation { repository.delete(id) }

    fun clear() = runOperation { repository.clear() }

    private fun runOperation(action: suspend () -> Unit) {
        if (operation.value == Operation.WORKING) return
        operation.value = Operation.WORKING
        viewModelScope.launch {
            operation.value = try {
                action()
                Operation.DONE
            } catch (_: SQLException) {
                Operation.FAILED
            }
        }
    }

    enum class Operation { IDLE, WORKING, DONE, FAILED }
}
