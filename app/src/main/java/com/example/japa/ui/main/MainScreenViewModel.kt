package com.example.japa.ui.main

import androidx.lifecycle.ViewModel
import com.example.japa.data.JapaRepository
import kotlinx.coroutines.flow.StateFlow

class MainScreenViewModel(private val repository: JapaRepository) : ViewModel() {
    val japaCount: StateFlow<Int> = repository.japaCount
    val malaCount: StateFlow<Int> = repository.malaCount

    fun incrementJapa(onMalaCompleted: () -> Unit = {}) {
        repository.incrementJapa(onMalaCompleted)
    }

    fun decrementJapa() {
        repository.decrementJapa()
    }

    fun resetAll() {
        repository.resetAll()
    }

    fun resetJapa() {
        repository.resetJapa()
    }

    fun resetMala() {
        repository.resetMala()
    }
}
