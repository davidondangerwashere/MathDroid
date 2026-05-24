package com.mathdroid.app.engine.calculator

import javax.inject.Inject
import javax.inject.Singleton

data class CalcResult(val result: String, val isError: Boolean, val errorMessage: String = "")

@Singleton
class CalculatorEngine @Inject constructor() {
    fun evaluate(expression: String): CalcResult = CalcResult("0", false)
}
