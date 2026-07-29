package com.example.current_loop.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel() : ViewModel() {

    data class CalculatorUiState(
        val tMin: String = "",
        val jMin: String = "",
        val tMax: String = "",
        val jMax: String = "",
        val jMeasured: String = "",
        val result: String? = null,
        val error: String? = null,
    )

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onEvent(event: CalculatorEvent) {
        when (event) {
            is CalculatorEvent.UpdateTMin -> _uiState.update { it.copy(tMin = event.value) }
            is CalculatorEvent.UpdateJMin -> _uiState.update { it.copy(jMin = event.value) }
            is CalculatorEvent.UpdateTMax -> _uiState.update { it.copy(tMax = event.value) }
            is CalculatorEvent.UpdateJMax -> _uiState.update { it.copy(jMax = event.value) }
            is CalculatorEvent.UpdateJMeasured -> _uiState.update { it.copy(jMeasured = event.value) }
            is CalculatorEvent.Calculate -> calculate()
        }
    }

    fun calculate() {
        val state = _uiState.value

        val tH = state.tMin.toDoubleOrNull()
        val jH = state.jMin.toDoubleOrNull()
        val tV = state.tMax.toDoubleOrNull()
        val jV = state.jMax.toDoubleOrNull()
        val j = state.jMeasured.toDoubleOrNull()

        if (tH != null && jH != null && tV != null && jV != null && j != null) {
            if (jV == jH) {
                _uiState.update { it.copy(error = "Границы тока не могут быть равны", result = null) }
            }
            else {
                val res = tH + (tV -tH) * ((j - jH) / (jV - jH))
                _uiState.update { it.copy(result = String.format("%.2f °C", res), error = null) }
            }
        }
        else {
            _uiState.update { it.copy(error = "Заполните все поля", result = null) }
        }
    }
}

sealed class CalculatorEvent {
    data class UpdateTMin(val value: String) : CalculatorEvent()
    data class UpdateJMin(val value: String) : CalculatorEvent()
    data class UpdateTMax(val value: String) : CalculatorEvent()
    data class UpdateJMax(val value: String) : CalculatorEvent()
    data class UpdateJMeasured(val value: String) : CalculatorEvent()
    object Calculate : CalculatorEvent()
}