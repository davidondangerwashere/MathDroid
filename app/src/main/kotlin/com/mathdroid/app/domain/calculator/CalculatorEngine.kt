package com.mathdroid.app.domain.calculator

import org.mariuszgromada.math.mxparser.Expression
import org.mariuszgromada.math.mxparser.mXparser

object CalculatorEngine {
    // এখন আমরা প্যারামিটার হিসেবে mode নিচ্ছি (DEG বা RAD)
    fun evaluate(expression: String, isDegree: Boolean): String {
        return try {
            // যদি Degree হয় তবে mXparser-কে সেই মোডে সেট করতে হয়
            if (isDegree) {
                mXparser.setDegreesMode()
            } else {
                mXparser.setRadiansMode()
            }
            
            val ex = Expression(expression)
            val result = ex.calculate()
            
            if (result.isNaN()) "Error" else result.toString()
        } catch (e: Exception) {
            "Error"
        }
    }
}
