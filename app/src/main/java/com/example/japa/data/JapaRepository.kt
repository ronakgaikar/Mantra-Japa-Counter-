package com.example.japa.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JapaRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("japa_prefs", Context.MODE_PRIVATE)

    private val _japaCount = MutableStateFlow(prefs.getInt("japa_count", 0))
    val japaCount: StateFlow<Int> = _japaCount.asStateFlow()

    private val _malaCount = MutableStateFlow(prefs.getInt("mala_count", 0))
    val malaCount: StateFlow<Int> = _malaCount.asStateFlow()

    fun setJapaCount(count: Int) {
        _japaCount.value = count
        prefs.edit().putInt("japa_count", count).apply()
    }

    fun setMalaCount(count: Int) {
        _malaCount.value = count
        prefs.edit().putInt("mala_count", count).apply()
    }

    fun incrementJapa(onMalaCompleted: () -> Unit) {
        val currentJapa = _japaCount.value
        if (currentJapa == 108) {
            setJapaCount(1)
            setMalaCount(_malaCount.value + 1)
            onMalaCompleted()
        } else {
            setJapaCount(currentJapa + 1)
        }
    }

    fun decrementJapa() {
        val currentJapa = _japaCount.value
        if (currentJapa > 0) {
            setJapaCount(currentJapa - 1)
        }
    }

    fun resetAll() {
        setJapaCount(0)
        setMalaCount(0)
    }

    fun resetJapa() {
        setJapaCount(0)
    }

    fun resetMala() {
        setMalaCount(0)
    }
}
