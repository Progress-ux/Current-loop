package com.example.current_loop.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class MainViewModel() : ViewModel() {

    data class CalculatorUiState(
        val tempMin: String = "",
        val currentMin: String = "",
        val tempMax: String = "",
        val currentMax: String = "",
        val measuredCurrent: String = "",
        val result: String? = null,
        val error: String? = null,
    )

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onEvent(event: CalculatorEvent) {
        when (event) {
            is CalculatorEvent.UpdateTempMin -> _uiState.update { it.copy(tempMin = event.value) }
            is CalculatorEvent.UpdateCurrentMin -> _uiState.update { it.copy(currentMin = event.value) }
            is CalculatorEvent.UpdateTempMax -> _uiState.update { it.copy(tempMax = event.value) }
            is CalculatorEvent.UpdateCurrentMax -> _uiState.update { it.copy(currentMax = event.value) }
            is CalculatorEvent.UpdateMeasuredCurrent -> _uiState.update { it.copy(measuredCurrent = event.value) }
            is CalculatorEvent.Calculate -> calculate()
        }
    }

    fun calculate() {
        val state = _uiState.value

        val tH = state.tempMin.toDoubleOrNull()
        val jH = state.currentMin.toDoubleOrNull()
        val tV = state.tempMax.toDoubleOrNull()
        val jV = state.currentMax.toDoubleOrNull()
        val j = state.measuredCurrent.toDoubleOrNull()

        if (tH != null && jH != null && tV != null && jV != null && j != null) {
            if (jV == jH) {
                _uiState.update { it.copy(error = "Границы тока не могут быть равны", result = null) }
            }
            else {
                val res = tH + (tV -tH) * ((j - jH) / (jV - jH))
                _uiState.update { it.copy(result = String.format(Locale.getDefault(), "%.2f °C", res), error = null) }
            }
        }
        else {
            _uiState.update { it.copy(error = "Заполните все поля", result = null) }
        }
    }
}

sealed class CalculatorEvent {
    data class UpdateTempMin(val value: String) : CalculatorEvent()
    data class UpdateCurrentMin(val value: String) : CalculatorEvent()
    data class UpdateTempMax(val value: String) : CalculatorEvent()
    data class UpdateCurrentMax(val value: String) : CalculatorEvent()
    data class UpdateMeasuredCurrent(val value: String) : CalculatorEvent()
    object Calculate : CalculatorEvent()
}