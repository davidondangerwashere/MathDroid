package com.mathdroid.app.presentation.screen.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mathdroid.app.domain.calculator.CalculatorEngine
import com.mathdroid.app.domain.model.Calculation
import com.mathdroid.app.domain.repository.CalculationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val repository: CalculationRepository
) : ViewModel() {
    private val _display = MutableStateFlow("0")
    val display = _display

    fun onAction(action: String) {
        when (action) {
            "=" -> {
                val expression = _display.value
                val result = CalculatorEngine.evaluate(expression, true)
                _display.value = result
                
                viewModelScope.launch {
                    repository.insertCalculation(Calculation(expression = expression, result = result, module = "calculator"))
                }
            }
            "C" -> _display.value = "0"
            "DEL" -> _display.value = if (_display.value.length <= 1) "0" else _display.value.dropLast(1)
            else -> _display.value = if (_display.value == "0") action else _display.value + action
        }
    }
}
